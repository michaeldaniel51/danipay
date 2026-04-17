package com.dannycodes.danipay.bills.service;

import com.dannycodes.danipay.bills.entity.BillPayment;
import com.dannycodes.danipay.bills.entity.BillPaymentStatus;
import com.dannycodes.danipay.bills.entity.BillType;
import com.dannycodes.danipay.bills.entity.PayerType;
import com.dannycodes.danipay.bills.provider.BillsProvider;
import com.dannycodes.danipay.bills.provider.BillsCustomerVerifier;
import com.dannycodes.danipay.bills.provider.VtuResult;
import com.dannycodes.danipay.bills.repository.BillPaymentRepository;
import com.dannycodes.danipay.common.money.MoneyRules;
import com.dannycodes.danipay.common.web.BadRequestException;
import com.dannycodes.danipay.common.web.ConflictException;
import com.dannycodes.danipay.transaction.entity.Transaction;
import com.dannycodes.danipay.transaction.entity.TransactionStatus;
import com.dannycodes.danipay.wallet.entity.Wallet;
import com.dannycodes.danipay.wallet.service.WalletEngineService;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TvService {

	private final WalletEngineService walletEngineService;
	private final BillPaymentRepository billPaymentRepository;
	private final BillsProvider billsProvider;
	private final BillsCustomerVerifier billsCustomerVerifier;

	@Transactional(noRollbackFor = ConflictException.class)
	public BillPayment pay(Long userId, String reference, Long walletId, String phoneNumber, String service, String smartcardNumber,
		String variationCode, BigDecimal amount, PayerType payerType, BigDecimal cashCollectedAmount, String cashCurrency) {
		MoneyRules.requirePositive(amount, "amount");
		if (walletId == null) {
			throw new IllegalArgumentException("walletId is required");
		}
		if (phoneNumber == null || phoneNumber.isBlank()) {
			throw new IllegalArgumentException("phoneNumber is required");
		}
		if (service == null || service.isBlank()) {
			throw new IllegalArgumentException("service is required");
		}
		if (smartcardNumber == null || smartcardNumber.isBlank()) {
			throw new IllegalArgumentException("smartcardNumber is required");
		}
		if (variationCode == null || variationCode.isBlank()) {
			throw new IllegalArgumentException("variationCode is required");
		}

		BillPayment existing = billPaymentRepository.findByTransactionReference(reference).orElse(null);
		if (existing != null) {
			return existing;
		}

		BillsCustomerVerifier.CustomerVerificationResult verifiedCustomer = billsCustomerVerifier.verify(service, smartcardNumber, null);
		if (!verifiedCustomer.success()) {
			throw new BadRequestException("Invalid smartcard details: " + verifiedCustomer.message());
		}

		Wallet wallet = walletEngineService.getWalletForUser(userId, walletId);
		Transaction tx = walletEngineService.debitForBillPaymentForUser(userId, reference, walletId, amount, "TV subscription");

		BillPayment billPayment = BillPayment.builder()
			.transaction(tx)
			.billType(BillType.TV)
			.provider(billsProvider.getClass().getSimpleName())
			.payerType(payerType == null ? PayerType.WALLET : payerType)
			.performedByUserId(userId)
			.phoneNumber(phoneNumber)
			.serviceId(service)
			.customerId(smartcardNumber)
			.variationCode(variationCode)
			.amount(amount)
			.cashCollectedAmount(cashCollectedAmount)
			.cashCollectedCurrency(cashCurrency)
			.status(BillPaymentStatus.PENDING)
			.build();
		billPayment = billPaymentRepository.save(billPayment);

		VtuResult result = billsProvider.payTv(reference, phoneNumber, service, smartcardNumber, variationCode, amount, wallet.getCurrency());
		if (!result.isSuccess()) {
			walletEngineService.creditReversal(reference + "-REV", walletId, amount, wallet.getCurrency(), "TV reversal");
			billPayment.setStatus(BillPaymentStatus.FAILED);
			billPayment.setProviderReference(result.getProviderReference());
			billPaymentRepository.save(billPayment);
			walletEngineService.updateStatus(reference, TransactionStatus.FAILED);
			throw new ConflictException("TV payment failed: " + result.getMessage());
		}

		billPayment.setStatus(BillPaymentStatus.SUCCESS);
		billPayment.setProviderReference(result.getProviderReference());
		billPaymentRepository.save(billPayment);
		walletEngineService.updateStatus(reference, TransactionStatus.SUCCESS);
		return billPayment;
	}
}
