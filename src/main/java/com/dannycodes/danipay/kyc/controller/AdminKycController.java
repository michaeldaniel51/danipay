package com.dannycodes.danipay.kyc.controller;

import com.dannycodes.danipay.kyc.dto.AdminKycResponse;
import com.dannycodes.danipay.kyc.dto.AdminKycStatusUpdateRequest;
import com.dannycodes.danipay.kyc.entity.KycMethod;
import com.dannycodes.danipay.kyc.entity.KycStatus;
import com.dannycodes.danipay.kyc.service.AdminKycAppService;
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
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;
import org.springframework.http.ResponseEntity;

@RestController
@RequestMapping("/api/admin/kyc")
@RequiredArgsConstructor
public class AdminKycController {

	private final AdminKycAppService adminKycAppService;

	@GetMapping
	@PreAuthorize("hasAuthority('PERM_KYC_VIEW_ANY')")
	public Page<AdminKycResponse> list(
		@RequestParam(required = false) String q,
		@RequestParam(required = false) Long userId,
		@RequestParam(required = false) KycStatus status,
		@RequestParam(required = false) KycMethod method,
		@RequestParam(required = false) Instant from,
		@RequestParam(required = false) Instant to,
		@RequestParam(defaultValue = "0") int page,
		@RequestParam(defaultValue = "50") int size,
		HttpServletRequest httpRequest
	) {
		return adminKycAppService.list(q, userId, status, method, from, to, page, size, httpRequest);
	}

	@PutMapping("/{userId}/status")
	@PreAuthorize("hasAuthority('PERM_KYC_DECIDE')")
	public AdminKycResponse updateStatus(@PathVariable Long userId, @RequestBody AdminKycStatusUpdateRequest request,
		HttpServletRequest httpRequest) {
		return adminKycAppService.updateStatus(userId, request, httpRequest);
	}

	@GetMapping(value = "/export.csv", produces = "text/csv")
	@PreAuthorize("hasAuthority('PERM_KYC_VIEW_ANY')")
	public ResponseEntity<StreamingResponseBody> exportCsv(
		@RequestParam(required = false) String q,
		@RequestParam(required = false) Long userId,
		@RequestParam(required = false) KycStatus status,
		@RequestParam(required = false) KycMethod method,
		@RequestParam(required = false) Instant from,
		@RequestParam(required = false) Instant to,
		@RequestParam(defaultValue = "1000") int chunkSize,
		HttpServletRequest httpRequest
	) {
		return adminKycAppService.exportCsv(q, userId, status, method, from, to, chunkSize, httpRequest);
	}
}
