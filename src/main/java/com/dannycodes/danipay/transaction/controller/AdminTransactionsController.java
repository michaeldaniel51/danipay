package com.dannycodes.danipay.transaction.controller;

import com.dannycodes.danipay.transaction.dto.TransactionResponse;
import com.dannycodes.danipay.transaction.entity.TransactionStatus;
import com.dannycodes.danipay.transaction.entity.TransactionType;
import com.dannycodes.danipay.transaction.service.AdminTransactionsAppService;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

@RestController
@RequestMapping("/api/admin/transactions")
@RequiredArgsConstructor
public class AdminTransactionsController {

	private final AdminTransactionsAppService adminTransactionsAppService;

	@GetMapping
	@PreAuthorize("hasAuthority('PERM_TRANSACTION_VIEW_ANY')")
	public Page<TransactionResponse> list(
		@RequestParam(required = false) String reference,
		@RequestParam(required = false) TransactionType type,
		@RequestParam(required = false) TransactionStatus status,
		@RequestParam(required = false) String currency,
		@RequestParam(required = false) Long walletId,
		@RequestParam(required = false) Long fromWalletId,
		@RequestParam(required = false) Long toWalletId,
		@RequestParam(required = false) Instant from,
		@RequestParam(required = false) Instant to,
		@RequestParam(defaultValue = "0") int page,
		@RequestParam(defaultValue = "50") int size,
		HttpServletRequest httpRequest
	) {
		return adminTransactionsAppService.list(reference, type, status, currency, walletId, fromWalletId, toWalletId, from, to, page, size,
			httpRequest);
	}

	@GetMapping(value = "/export.csv", produces = "text/csv")
	@PreAuthorize("hasAuthority('PERM_TRANSACTION_VIEW_ANY')")
	public ResponseEntity<StreamingResponseBody> exportCsv(
		@RequestParam(required = false) String reference,
		@RequestParam(required = false) TransactionType type,
		@RequestParam(required = false) TransactionStatus status,
		@RequestParam(required = false) String currency,
		@RequestParam(required = false) Long walletId,
		@RequestParam(required = false) Long fromWalletId,
		@RequestParam(required = false) Long toWalletId,
		@RequestParam(required = false) Instant from,
		@RequestParam(required = false) Instant to,
		@RequestParam(defaultValue = "1000") int chunkSize,
		HttpServletRequest httpRequest
	) {
		return adminTransactionsAppService.exportCsv(reference, type, status, currency, walletId, fromWalletId, toWalletId, from, to, chunkSize,
			httpRequest);
	}
}
