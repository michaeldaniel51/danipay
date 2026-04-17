package com.dannycodes.danipay.audit.controller;

import com.dannycodes.danipay.audit.dto.AuditLogResponse;
import com.dannycodes.danipay.audit.service.AdminAuditQueryService;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/audit")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('PERM_AUDIT_VIEW')")
public class AdminAuditController {

	private final AdminAuditQueryService adminAuditQueryService;

	@GetMapping("/logs")
	public Page<AuditLogResponse> logs(
		@RequestParam(required = false) Long userId,
		@RequestParam(required = false) String action,
		@RequestParam(required = false) String entityType,
		@RequestParam(required = false) String entityId,
		@RequestParam(required = false) Instant from,
		@RequestParam(required = false) Instant to,
		@RequestParam(defaultValue = "0") int page,
		@RequestParam(defaultValue = "50") int size
	) {
		return adminAuditQueryService.logs(userId, action, entityType, entityId, from, to, page, size);
	}
}
