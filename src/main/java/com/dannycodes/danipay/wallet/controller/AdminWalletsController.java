package com.dannycodes.danipay.wallet.controller;

import com.dannycodes.danipay.wallet.dto.AdminWalletResponse;
import com.dannycodes.danipay.wallet.dto.UpdateWalletStatusRequest;
import com.dannycodes.danipay.wallet.entity.WalletCategory;
import com.dannycodes.danipay.wallet.entity.WalletStatus;
import com.dannycodes.danipay.wallet.service.AdminWalletsAppService;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

@RestController
@RequestMapping("/api/admin/wallets")
@RequiredArgsConstructor
public class AdminWalletsController {

	private final AdminWalletsAppService adminWalletsAppService;

	@GetMapping
	@PreAuthorize("hasAuthority('PERM_WALLET_VIEW_ANY')")
	public Page<AdminWalletResponse> list(
		@RequestParam(required = false) Long userId,
		@RequestParam(required = false) String currency,
		@RequestParam(required = false) WalletCategory category,
		@RequestParam(required = false) WalletStatus status,
		@RequestParam(required = false) Instant from,
		@RequestParam(required = false) Instant to,
		@RequestParam(defaultValue = "0") int page,
		@RequestParam(defaultValue = "50") int size,
		HttpServletRequest httpRequest
	) {
		return adminWalletsAppService.list(userId, currency, category, status, from, to, page, size, httpRequest);
	}

	@GetMapping("/{walletId}")
	@PreAuthorize("hasAuthority('PERM_WALLET_VIEW_ANY')")
	public AdminWalletResponse get(@PathVariable Long walletId, HttpServletRequest httpRequest) {
		return adminWalletsAppService.get(walletId, httpRequest);
	}

	@PutMapping("/{walletId}/status")
	@PreAuthorize("hasAuthority('PERM_WALLET_STATUS_UPDATE')")
	public AdminWalletResponse updateStatus(@PathVariable Long walletId, @RequestBody UpdateWalletStatusRequest request,
		HttpServletRequest httpRequest) {
		return adminWalletsAppService.updateStatus(walletId, request, httpRequest);
	}

	@GetMapping(value = "/export.csv", produces = "text/csv")
	@PreAuthorize("hasAuthority('PERM_WALLET_VIEW_ANY')")
	public ResponseEntity<StreamingResponseBody> exportCsv(
		@RequestParam(required = false) Long userId,
		@RequestParam(required = false) String currency,
		@RequestParam(required = false) WalletCategory category,
		@RequestParam(required = false) WalletStatus status,
		@RequestParam(required = false) Instant from,
		@RequestParam(required = false) Instant to,
		@RequestParam(defaultValue = "1000") int chunkSize,
		HttpServletRequest httpRequest
	) {
		return adminWalletsAppService.exportCsv(userId, currency, category, status, from, to, chunkSize, httpRequest);
	}
}
