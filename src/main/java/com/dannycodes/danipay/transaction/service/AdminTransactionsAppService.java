package com.dannycodes.danipay.transaction.service;

import com.dannycodes.danipay.audit.service.AuditService;
import com.dannycodes.danipay.common.web.StreamingCsvResponse;
import com.dannycodes.danipay.security.CurrentUser;
import com.dannycodes.danipay.transaction.dto.TransactionResponse;
import com.dannycodes.danipay.transaction.entity.TransactionStatus;
import com.dannycodes.danipay.transaction.entity.TransactionType;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

@Service
@RequiredArgsConstructor
public class AdminTransactionsAppService {

	private final AuditService auditService;
	private final AdminTransactionQueryService adminTransactionQueryService;

	public Page<TransactionResponse> list(
		String reference,
		TransactionType type,
		TransactionStatus status,
		String currency,
		Long walletId,
		Long fromWalletId,
		Long toWalletId,
		Instant from,
		Instant to,
		int page,
		int size,
		HttpServletRequest httpRequest
	) {
		if (size < 1 || size > 200) {
			throw new IllegalArgumentException("size must be between 1 and 200");
		}
		Page<TransactionResponse> res = adminTransactionQueryService.search(reference, type, status, currency, walletId, fromWalletId, toWalletId,
			from, to, page, size);
		Long adminUserId = CurrentUser.id();
		auditService.log(adminUserId, "ADMIN_TRANSACTIONS_LIST", "Transaction", null, httpRequest, Map.of(
			"page", page,
			"size", size,
			"count", res.getNumberOfElements()
		));
		return res;
	}

	public ResponseEntity<StreamingResponseBody> exportCsv(
		String reference,
		TransactionType type,
		TransactionStatus status,
		String currency,
		Long walletId,
		Long fromWalletId,
		Long toWalletId,
		Instant from,
		Instant to,
		int chunkSize,
		HttpServletRequest httpRequest
	) {
		StreamingResponseBody body = adminTransactionQueryService.exportCsv(reference, type, status, currency, walletId, fromWalletId, toWalletId,
			from, to, chunkSize);
		Long adminUserId = CurrentUser.id();
		auditService.log(adminUserId, "ADMIN_TRANSACTIONS_EXPORT_CSV", "Transaction", null, httpRequest, Map.of());
		return StreamingCsvResponse.download("transactions.csv", body);
	}
}

