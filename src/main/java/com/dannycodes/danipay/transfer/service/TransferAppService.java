package com.dannycodes.danipay.transfer.service;

import com.dannycodes.danipay.audit.service.AuditService;
import com.dannycodes.danipay.security.CurrentUser;
import com.dannycodes.danipay.transaction.dto.TransactionResponse;
import com.dannycodes.danipay.transaction.entity.Transaction;
import com.dannycodes.danipay.transfer.dto.TransferRequest;
import com.dannycodes.danipay.verification.VerifiedUserGuard;
import com.dannycodes.danipay.wallet.service.WalletEngineService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TransferAppService {

	private final WalletEngineService walletEngineService;
	private final AuditService auditService;
	private final VerifiedUserGuard verifiedUserGuard;

	@Transactional
	public TransactionResponse transfer(TransferRequest request, HttpServletRequest httpRequest) {
		Long userId = CurrentUser.id();
		verifiedUserGuard.requireVerifiedForMoneyOps();
		Long fromWalletId = walletEngineService.resolveWalletForUser(userId, request.getFromWalletId()).getId();
		Transaction tx = walletEngineService.transferForUser(
			userId,
			request.getReference(),
			fromWalletId,
			request.getToWalletId(),
			request.getAmount(),
			"Wallet transfer"
		);
		auditService.log(userId, "TRANSFER_SEND", "Transaction", tx.getReference(), httpRequest, Map.of(
			"fromWalletId", fromWalletId,
			"toWalletId", request.getToWalletId(),
			"amount", request.getAmount().toPlainString()
		));
		return toResponse(tx);
	}

	@Transactional(readOnly = true)
	public TransactionResponse getByReference(String reference, HttpServletRequest httpRequest) {
		Long userId = CurrentUser.id();
		auditService.log(userId, "TRANSFER_VIEW", "Transaction", reference, httpRequest, Map.of());
		Transaction tx = walletEngineService.getByReferenceForUser(userId, reference);
		return toResponse(tx);
	}

	private TransactionResponse toResponse(Transaction tx) {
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
