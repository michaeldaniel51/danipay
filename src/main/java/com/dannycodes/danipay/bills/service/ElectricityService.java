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
public class ElectricityService {

	private final WalletEngineService walletEngineService;
	private final BillPaymentRepository billPaymentRepository;
	private final BillsProvider billsProvider;
	private final BillsCustomerVerifier billsCustomerVerifier;

	@Transactional(noRollbackFor = ConflictException.class)
	public BillPayment pay(Long userId, String reference, Long walletId, String phoneNumber, String disco, String meterNumber,
		String meterType, BigDecimal amount, PayerType payerType, BigDecimal cashCollectedAmount, String cashCurrency) {
		MoneyRules.requirePositive(amount, "amount");
		if (walletId == null) {
			throw new IllegalArgumentException("walletId is required");
		}
		if (phoneNumber == null || phoneNumber.isBlank()) {
			throw new IllegalArgumentException("phoneNumber is required");
		}
		if (disco == null || disco.isBlank()) {
			throw new IllegalArgumentException("disco is required");
		}
		if (meterNumber == null || meterNumber.isBlank()) {
			throw new IllegalArgumentException("meterNumber is required");
		}
		String variationCode = (meterType == null || meterType.isBlank()) ? "prepaid" : meterType.trim().toLowerCase();
		if (!variationCode.equals("prepaid") && !variationCode.equals("postpaid")) {
			throw new IllegalArgumentException("meterType must be PREPAID or POSTPAID");
		}

		BillPayment existing = billPaymentRepository.findByTransactionReference(reference).orElse(null);
		if (existing != null) {
			return existing;
		}

		BillsCustomerVerifier.CustomerVerificationResult verifiedCustomer = billsCustomerVerifier.verify(disco, meterNumber, variationCode);
		if (!verifiedCustomer.success()) {
			throw new BadRequestException("Invalid meter details: " + verifiedCustomer.message());
		}

		Wallet wallet = walletEngineService.getWalletForUser(userId, walletId);
		Transaction tx = walletEngineService.debitForBillPaymentForUser(userId, reference, walletId, amount, "Electricity payment");

		BillPayment billPayment = BillPayment.builder()
			.transaction(tx)
			.billType(BillType.ELECTRICITY)
			.provider(billsProvider.getClass().getSimpleName())
			.payerType(payerType == null ? PayerType.WALLET : payerType)
			.performedByUserId(userId)
			.phoneNumber(phoneNumber)
			.serviceId(disco)
			.customerId(meterNumber)
			.variationCode(variationCode)
			.amount(amount)
			.cashCollectedAmount(cashCollectedAmount)
			.cashCollectedCurrency(cashCurrency)
			.status(BillPaymentStatus.PENDING)
			.build();
		billPayment = billPaymentRepository.save(billPayment);

		VtuResult result = billsProvider.payElectricity(reference, phoneNumber, disco, meterNumber, variationCode, amount,
			wallet.getCurrency());
		if (!result.isSuccess()) {
			walletEngineService.creditReversal(reference + "-REV", walletId, amount, wallet.getCurrency(), "Electricity reversal");
			billPayment.setStatus(BillPaymentStatus.FAILED);
			billPayment.setProviderReference(result.getProviderReference());
			billPaymentRepository.save(billPayment);
			walletEngineService.updateStatus(reference, TransactionStatus.FAILED);
			throw new ConflictException("Electricity payment failed: " + result.getMessage());
		}

		billPayment.setStatus(BillPaymentStatus.SUCCESS);
		billPayment.setProviderReference(result.getProviderReference());
		billPaymentRepository.save(billPayment);
		walletEngineService.updateStatus(reference, TransactionStatus.SUCCESS);
		return billPayment;
	}
}
