package com.dannycodes.danipay.payments.service;

import com.dannycodes.danipay.audit.service.AuditService;
import com.dannycodes.danipay.common.web.BadRequestException;
import com.dannycodes.danipay.payments.dto.PaystackInitializeFundingRequest;
import com.dannycodes.danipay.payments.dto.PaystackInitializeFundingResponse;
import com.dannycodes.danipay.payments.paystack.PaystackInitializeResponse;
import com.dannycodes.danipay.security.CurrentUser;
import com.dannycodes.danipay.transaction.dto.TransactionResponse;
import com.dannycodes.danipay.transaction.entity.Transaction;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PaystackPaymentsAppService {

	private final PaystackFundingService paystackFundingService;
	private final AuditService auditService;

	public PaystackInitializeFundingResponse initialize(PaystackInitializeFundingRequest request, HttpServletRequest httpRequest) {
		Long userId = CurrentUser.id();
		PaystackInitializeResponse response = paystackFundingService.initialize(
			userId,
			request.getWalletId(),
			request.getAmount(),
			request.getCallbackUrl()
		);
		if (response.getData() == null) {
			throw new BadRequestException("Paystack initialization failed");
		}
		auditService.log(userId, "PAYSTACK_INITIALIZE", "FundingAttempt", response.getData().getReference(), httpRequest, Map.of(
			"walletId", request.getWalletId(),
			"amount", request.getAmount().toPlainString()
		));
		return PaystackInitializeFundingResponse.builder()
			.reference(response.getData().getReference())
			.authorizationUrl(response.getData().getAuthorizationUrl())
			.accessCode(response.getData().getAccessCode())
			.expiresAt(paystackFundingService.estimateExpiry())
			.build();
	}

	public TransactionResponse verify(String reference, HttpServletRequest httpRequest) {
		Long userId = CurrentUser.id();
		Transaction tx = paystackFundingService.verifyAndCredit(userId, reference);
		auditService.log(userId, "PAYSTACK_VERIFY", "Transaction", tx.getReference(), httpRequest, Map.of(
			"status", tx.getStatus().name()
		));
		return TransactionResponse.builder()
			.id(tx.getId())
			.reference(tx.getReference())
			.type(tx.getType().name())
			.status(tx.getStatus().name())
			.amount(tx.getAmount())
			.currency(tx.getCurrency())
			.fromWalletId(tx.getFromWalletId())
			.toWalletId(tx.getToWalletId())
			.narration(tx.getNarration())
			.createdAt(tx.getCreatedAt())
			.build();
	}
}

