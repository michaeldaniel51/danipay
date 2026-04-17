package com.dannycodes.danipay.bills.service;

import com.dannycodes.danipay.bills.entity.BillPayment;
import com.dannycodes.danipay.bills.entity.BillPaymentStatus;
import com.dannycodes.danipay.bills.entity.BillType;
import com.dannycodes.danipay.bills.entity.PayerType;
import com.dannycodes.danipay.bills.provider.BillsProvider;
import com.dannycodes.danipay.bills.provider.VtuResult;
import com.dannycodes.danipay.bills.repository.BillPaymentRepository;
import com.dannycodes.danipay.common.money.MoneyRules;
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
public class DataService {

	private final WalletEngineService walletEngineService;
	private final BillPaymentRepository billPaymentRepository;
	private final BillsProvider billsProvider;

	@Transactional(noRollbackFor = ConflictException.class)
	public BillPayment purchase(Long userId, String reference, Long walletId, String phoneNumber, String network, String variationCode,
		BigDecimal amount, PayerType payerType, BigDecimal cashCollectedAmount, String cashCurrency) {
		MoneyRules.requirePositive(amount, "amount");
		if (walletId == null) {
			throw new IllegalArgumentException("walletId is required");
		}
		if (phoneNumber == null || phoneNumber.isBlank()) {
			throw new IllegalArgumentException("phoneNumber is required");
		}
		if (network == null || network.isBlank()) {
			throw new IllegalArgumentException("network is required");
		}
		if (variationCode == null || variationCode.isBlank()) {
			throw new IllegalArgumentException("variationCode is required");
		}

		BillPayment existing = billPaymentRepository.findByTransactionReference(reference).orElse(null);
		if (existing != null) {
			return existing;
		}

		Wallet wallet = walletEngineService.getWalletForUser(userId, walletId);
		Transaction tx = walletEngineService.debitForBillPaymentForUser(userId, reference, walletId, amount, "Data purchase");

		BillPayment billPayment = BillPayment.builder()
			.transaction(tx)
			.billType(BillType.DATA)
			.provider(billsProvider.getClass().getSimpleName())
			.payerType(payerType == null ? PayerType.WALLET : payerType)
			.performedByUserId(userId)
			.phoneNumber(phoneNumber)
			.network(network.toUpperCase())
			.serviceId(network.toLowerCase() + "-data")
			.variationCode(variationCode)
			.amount(amount)
			.cashCollectedAmount(cashCollectedAmount)
			.cashCollectedCurrency(cashCurrency)
			.status(BillPaymentStatus.PENDING)
			.build();
		billPayment = billPaymentRepository.save(billPayment);

		VtuResult result = billsProvider.purchaseData(reference, phoneNumber, network, variationCode, amount, wallet.getCurrency());
		if (!result.isSuccess()) {
			walletEngineService.creditReversal(reference + "-REV", walletId, amount, wallet.getCurrency(), "Data reversal");
			billPayment.setStatus(BillPaymentStatus.FAILED);
			billPayment.setProviderReference(result.getProviderReference());
			billPaymentRepository.save(billPayment);
			walletEngineService.updateStatus(reference, TransactionStatus.FAILED);
			throw new ConflictException("Data purchase failed: " + result.getMessage());
		}

		billPayment.setStatus(BillPaymentStatus.SUCCESS);
		billPayment.setProviderReference(result.getProviderReference());
		billPaymentRepository.save(billPayment);
		walletEngineService.updateStatus(reference, TransactionStatus.SUCCESS);
		return billPayment;
	}
}
