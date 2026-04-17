package com.dannycodes.danipay.auth.controller;

import com.dannycodes.danipay.auth.dto.AdminUserResponse;
import com.dannycodes.danipay.auth.entity.UserRole;
import com.dannycodes.danipay.auth.entity.UserStatus;
import com.dannycodes.danipay.auth.service.AdminUsersAppService;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.dannycodes.danipay.common.web.StreamingCsvResponse;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminUsersQueryController {

	private final AdminUsersAppService adminUsersAppService;

	@GetMapping
	@PreAuthorize("hasAuthority('PERM_USER_READ')")
	public Page<AdminUserResponse> list(
		@RequestParam(required = false) String q,
		@RequestParam(required = false) UserStatus status,
		@RequestParam(required = false) UserRole legacyRole,
		@RequestParam(required = false) Boolean emailVerified,
		@RequestParam(required = false) Boolean phoneVerified,
		@RequestParam(required = false) Instant from,
		@RequestParam(required = false) Instant to,
		@RequestParam(defaultValue = "0") int page,
		@RequestParam(defaultValue = "50") int size,
		HttpServletRequest httpRequest
	) {
		return adminUsersAppService.list(q, status, legacyRole, emailVerified, phoneVerified, from, to, page, size, httpRequest);
	}

	@GetMapping("/{userId}")
	@PreAuthorize("hasAuthority('PERM_USER_READ')")
	public AdminUserResponse get(@PathVariable Long userId, HttpServletRequest httpRequest) {
		return adminUsersAppService.get(userId, httpRequest);
	}

	@GetMapping(value = "/export.csv", produces = "text/csv")
	@PreAuthorize("hasAuthority('PERM_USER_READ')")
	public ResponseEntity<StreamingResponseBody> exportCsv(
		@RequestParam(required = false) String q,
		@RequestParam(required = false) UserStatus status,
		@RequestParam(required = false) UserRole legacyRole,
		@RequestParam(required = false) Boolean emailVerified,
		@RequestParam(required = false) Boolean phoneVerified,
		@RequestParam(required = false) Instant from,
		@RequestParam(required = false) Instant to,
		@RequestParam(defaultValue = "1000") int chunkSize,
		HttpServletRequest httpRequest
	) {
		StreamingResponseBody body = adminUsersAppService.exportCsv(q, status, legacyRole, emailVerified, phoneVerified, from, to, chunkSize,
			httpRequest);
		return StreamingCsvResponse.download("users.csv", body);
	}
}
