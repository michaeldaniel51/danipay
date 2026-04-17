package com.dannycodes.danipay.kyc.service;

import com.dannycodes.danipay.audit.service.AuditService;
import com.dannycodes.danipay.common.web.StreamingCsvResponse;
import com.dannycodes.danipay.kyc.dto.AdminKycResponse;
import com.dannycodes.danipay.kyc.dto.AdminKycStatusUpdateRequest;
import com.dannycodes.danipay.kyc.entity.KycMethod;
import com.dannycodes.danipay.kyc.entity.KycStatus;
import com.dannycodes.danipay.security.CurrentUser;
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
public class AdminKycAppService {

	private final KycService kycService;
	private final AuditService auditService;
	private final AdminKycQueryService adminKycQueryService;

	public Page<AdminKycResponse> list(
		String q,
		Long userId,
		KycStatus status,
		KycMethod method,
		Instant from,
		Instant to,
		int page,
		int size,
		HttpServletRequest httpRequest
	) {
		if (size < 1 || size > 200) {
			throw new IllegalArgumentException("size must be between 1 and 200");
		}
		Page<AdminKycResponse> res = adminKycQueryService.search(q, userId, status, method, from, to, page, size);
		Long adminUserId = CurrentUser.id();
		auditService.log(adminUserId, "ADMIN_KYC_LIST", "KycRecord", null, httpRequest, Map.of(
			"page", page,
			"size", size,
			"count", res.getNumberOfElements()
		));
		return res;
	}

	public AdminKycResponse updateStatus(Long userId, AdminKycStatusUpdateRequest request, HttpServletRequest httpRequest) {
		if (request.getStatus() == null) {
			throw new IllegalArgumentException("status is required");
		}
		var updated = kycService.overrideStatus(userId, request.getStatus(), request.getNote());
		Long adminUserId = CurrentUser.id();
		auditService.log(adminUserId, "ADMIN_KYC_STATUS_UPDATE", "KycRecord", String.valueOf(updated.getId()), httpRequest, Map.of(
			"userId", userId,
			"status", request.getStatus().name()
		));
		AdminKycResponse res = adminKycQueryService.getForUser(userId);
		return res == null ? AdminKycResponse.builder()
			.id(updated.getId())
			.userId(updated.getSubjectId())
			.status(updated.getStatus().name())
			.method(updated.getMethod() == null ? null : updated.getMethod().name())
			.fullName(updated.getFullName())
			.build() : res;
	}

	public ResponseEntity<StreamingResponseBody> exportCsv(
		String q,
		Long userId,
		KycStatus status,
		KycMethod method,
		Instant from,
		Instant to,
		int chunkSize,
		HttpServletRequest httpRequest
	) {
		StreamingResponseBody body = adminKycQueryService.exportCsv(q, userId, status, method, from, to, chunkSize);
		Long adminUserId = CurrentUser.id();
		auditService.log(adminUserId, "ADMIN_KYC_EXPORT_CSV", "KycRecord", null, httpRequest, Map.of());
		return StreamingCsvResponse.download("kyc-records.csv", body);
	}
}
