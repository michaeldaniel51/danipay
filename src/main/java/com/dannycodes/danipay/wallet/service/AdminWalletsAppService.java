package com.dannycodes.danipay.wallet.service;

import com.dannycodes.danipay.audit.service.AuditService;
import com.dannycodes.danipay.common.web.StreamingCsvResponse;
import com.dannycodes.danipay.security.CurrentUser;
import com.dannycodes.danipay.wallet.dto.AdminWalletResponse;
import com.dannycodes.danipay.wallet.dto.UpdateWalletStatusRequest;
import com.dannycodes.danipay.wallet.entity.Wallet;
import com.dannycodes.danipay.wallet.entity.WalletCategory;
import com.dannycodes.danipay.wallet.entity.WalletStatus;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

@Service
@RequiredArgsConstructor
public class AdminWalletsAppService {

	private final AuditService auditService;
	private final AdminWalletQueryService adminWalletQueryService;
	private final AdminWalletAdminService adminWalletAdminService;

	public Page<AdminWalletResponse> list(
		Long userId,
		String currency,
		WalletCategory category,
		WalletStatus status,
		Instant from,
		Instant to,
		int page,
		int size,
		HttpServletRequest httpRequest
	) {
		if (size < 1 || size > 200) {
			throw new IllegalArgumentException("size must be between 1 and 200");
		}
		Page<AdminWalletResponse> res = adminWalletQueryService.search(userId, currency, category, status, from, to, page, size);
		Long adminUserId = CurrentUser.id();
		auditService.log(adminUserId, "ADMIN_WALLETS_LIST", "Wallet", null, httpRequest, Map.of(
			"page", page,
			"size", size,
			"count", res.getNumberOfElements()
		));
		return res;
	}

	public AdminWalletResponse get(Long walletId, HttpServletRequest httpRequest) {
		Wallet wallet = adminWalletQueryService.getById(walletId);
		Long adminUserId = CurrentUser.id();
		auditService.log(adminUserId, "ADMIN_WALLET_VIEW", "Wallet", String.valueOf(walletId), httpRequest, Map.of());
		return toResponse(wallet);
	}

	@Transactional
	public AdminWalletResponse updateStatus(Long walletId, UpdateWalletStatusRequest request, HttpServletRequest httpRequest) {
		if (request.getStatus() == null) {
			throw new IllegalArgumentException("status is required");
		}
		Wallet saved = adminWalletAdminService.updateStatus(walletId, request.getStatus());
		Long adminUserId = CurrentUser.id();
		auditService.log(adminUserId, "WALLET_STATUS_UPDATE", "Wallet", String.valueOf(walletId), httpRequest, Map.of(
			"status", request.getStatus().name()
		));
		return toResponse(saved);
	}

	public ResponseEntity<StreamingResponseBody> exportCsv(
		Long userId,
		String currency,
		WalletCategory category,
		WalletStatus status,
		Instant from,
		Instant to,
		int chunkSize,
		HttpServletRequest httpRequest
	) {
		StreamingResponseBody body = adminWalletQueryService.exportCsv(userId, currency, category, status, from, to, chunkSize);
		Long adminUserId = CurrentUser.id();
		auditService.log(adminUserId, "ADMIN_WALLETS_EXPORT_CSV", "Wallet", null, httpRequest, Map.of());
		return StreamingCsvResponse.download("wallets.csv", body);
	}

	private AdminWalletResponse toResponse(Wallet wallet) {
		return AdminWalletResponse.builder()
			.id(wallet.getId())
			.userId(wallet.getUserId())
			.currency(wallet.getCurrency())
			.category(wallet.getCategory().name())
			.balance(wallet.getBalance())
			.status(wallet.getStatus().name())
			.fineractAccountId(wallet.getFineractAccountId())
			.createdAt(wallet.getCreatedAt())
			.updatedAt(wallet.getUpdatedAt())
			.createdBy(wallet.getCreatedBy())
			.updatedBy(wallet.getUpdatedBy())
			.build();
	}
}

