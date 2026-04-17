package com.dannycodes.danipay.kyc.service;

import com.dannycodes.danipay.audit.service.AuditService;
import com.dannycodes.danipay.kyc.dto.KycResponse;
import com.dannycodes.danipay.kyc.dto.KycSubmitRequest;
import com.dannycodes.danipay.kyc.entity.KycRecord;
import com.dannycodes.danipay.security.CurrentUser;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class KycAppService {

	private final KycService kycService;
	private final AuditService auditService;

	public KycResponse submit(KycSubmitRequest body, HttpServletRequest httpRequest) {
		Long userId = CurrentUser.id();
		KycRecord record = kycService.submit(
			userId,
			body.getFullName(),
			body.getDateOfBirth(),
			body.getAddress(),
			body.getBvn(),
			body.getNin(),
			body.getPassportNumber(),
			body.getPassportImageUrl()
		);
		auditService.log(userId, "KYC_SUBMIT", "KycRecord", String.valueOf(record.getId()), httpRequest, Map.of(
			"method", record.getMethod() == null ? null : record.getMethod().name()
		));
		return toResponse(record);
	}

	public KycResponse me(HttpServletRequest httpRequest) {
		Long userId = CurrentUser.id();
		KycRecord record = kycService.getForUser(userId);
		if (record == null) {
			auditService.log(userId, "KYC_VIEW", "KycRecord", null, httpRequest, Map.of("status", "NOT_SUBMITTED"));
			return KycResponse.builder()
				.userId(userId)
				.status("NOT_SUBMITTED")
				.build();
		}
		auditService.log(userId, "KYC_VIEW", "KycRecord", String.valueOf(record.getId()), httpRequest, Map.of(
			"status", record.getStatus().name()
		));
		return toResponse(record);
	}

	private KycResponse toResponse(KycRecord record) {
		return KycResponse.builder()
			.id(record.getId())
			.userId(record.getSubjectId())
			.status(record.getStatus().name())
			.method(record.getMethod() == null ? null : record.getMethod().name())
			.fullName(record.getFullName())
			.dateOfBirth(record.getDateOfBirth())
			.address(record.getAddress())
			.bvnLast4(record.getBvnLast4())
			.ninLast4(record.getNinLast4())
			.passportLast4(record.getPassportLast4())
			.passportImageUrl(record.getPassportImageUrl())
			.verificationAttempts(record.getVerificationAttempts())
			.nextVerificationAt(record.getNextVerificationAt())
			.createdAt(record.getCreatedAt())
			.build();
	}
}
