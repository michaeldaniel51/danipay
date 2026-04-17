package com.dannycodes.danipay.transaction.service;

import com.dannycodes.danipay.audit.service.AuditService;
import com.dannycodes.danipay.security.CurrentUser;
import com.dannycodes.danipay.transaction.dto.TransactionResponse;
import com.dannycodes.danipay.transaction.entity.Transaction;
import com.dannycodes.danipay.transaction.repository.TransactionRepository;
import com.dannycodes.danipay.wallet.service.WalletEngineService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TransactionsAppService {

	private final TransactionRepository transactionRepository;
	private final WalletEngineService walletEngineService;
	private final AuditService auditService;

	public Page<TransactionResponse> list(Long walletId, int page, int size, HttpServletRequest httpRequest) {
		if (size < 1 || size > 200) {
			throw new IllegalArgumentException("size must be between 1 and 200");
		}
		Long userId = CurrentUser.id();
		Long targetWalletId = walletEngineService.resolveWalletForUser(userId, walletId).getId();
		PageRequest pr = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
		Page<TransactionResponse> res = transactionRepository.findAllForWallet(targetWalletId, pr).map(this::toResponse);
		auditService.log(userId, "TRANSACTIONS_LIST", "Wallet", String.valueOf(targetWalletId), httpRequest, Map.of(
			"page", page,
			"size", size,
			"count", res.getNumberOfElements()
		));
		return res;
	}

	public TransactionResponse get(String reference, HttpServletRequest httpRequest) {
		Long userId = CurrentUser.id();
		Transaction tx = walletEngineService.getByReferenceForUser(userId, reference);
		auditService.log(userId, "TRANSACTION_VIEW", "Transaction", reference, httpRequest, Map.of());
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
