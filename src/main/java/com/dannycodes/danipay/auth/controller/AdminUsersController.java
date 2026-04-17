package com.dannycodes.danipay.auth.controller;

import com.dannycodes.danipay.auth.dto.AdminUserResponse;
import com.dannycodes.danipay.auth.dto.CreateInternalUserRequest;
import com.dannycodes.danipay.auth.dto.ResetUserPasswordRequest;
import com.dannycodes.danipay.auth.dto.UpdateUserStatusRequest;
import com.dannycodes.danipay.auth.service.AdminUsersAppService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminUsersController {

	private final AdminUsersAppService adminUsersAppService;

	@PostMapping
	@PreAuthorize("hasAuthority('PERM_SECURITY_ADMIN')")
	public AdminUserResponse createInternalUser(@RequestBody CreateInternalUserRequest request, HttpServletRequest httpRequest) {
		return adminUsersAppService.createInternalUser(request, httpRequest);
	}

	@PostMapping("/{userId}/password/reset")
	@PreAuthorize("hasAuthority('PERM_SECURITY_ADMIN')")
	public Map<String, Object> resetUserPassword(@PathVariable Long userId, @RequestBody ResetUserPasswordRequest request,
		HttpServletRequest httpRequest) {
		return adminUsersAppService.resetPassword(userId, request, httpRequest);
	}

	@PutMapping("/{userId}/status")
	@PreAuthorize("hasAuthority('PERM_USER_STATUS_UPDATE')")
	public void updateStatus(@PathVariable Long userId, @RequestBody UpdateUserStatusRequest request, HttpServletRequest httpRequest) {
		adminUsersAppService.updateStatus(userId, request, httpRequest);
	}
}
