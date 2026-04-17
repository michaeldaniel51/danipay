package com.dannycodes.danipay.auth.service;

import com.dannycodes.danipay.audit.service.AuditService;
import com.dannycodes.danipay.auth.dto.AdminUserResponse;
import com.dannycodes.danipay.auth.dto.CreateInternalUserRequest;
import com.dannycodes.danipay.auth.dto.PasswordProvisionMode;
import com.dannycodes.danipay.auth.dto.RoleObjectResponse;
import com.dannycodes.danipay.auth.dto.ResetUserPasswordRequest;
import com.dannycodes.danipay.auth.dto.UpdateUserStatusRequest;
import com.dannycodes.danipay.auth.entity.User;
import com.dannycodes.danipay.auth.entity.UserRole;
import com.dannycodes.danipay.auth.entity.UserStatus;
import com.dannycodes.danipay.auth.repository.UserRepository;
import com.dannycodes.danipay.common.web.UnauthorizedException;
import com.dannycodes.danipay.notification.email.EmailSender;
import com.dannycodes.danipay.security.CurrentUser;
import com.dannycodes.danipay.security.rbac.entity.AppRole;
import com.dannycodes.danipay.security.rbac.entity.UserRoleAssignment;
import com.dannycodes.danipay.security.rbac.service.RbacAdminService;
import jakarta.servlet.http.HttpServletRequest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

@Service
@RequiredArgsConstructor
public class AdminUsersAppService {

	private static final SecureRandom RANDOM = new SecureRandom();
	private static final String GENERATED_PASSWORD_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789@#$_-!";

	private final AuditService auditService;
	private final AdminUserQueryService adminUserQueryService;
	private final AdminUserAdminService adminUserAdminService;
	private final AuthService authService;
	private final UserRepository userRepository;
	private final RbacAdminService rbacAdminService;
	private final EmailSender emailSender;
	private final SessionService sessionService;

	public Page<AdminUserResponse> list(
		String q,
		UserStatus status,
		UserRole legacyRole,
		Boolean emailVerified,
		Boolean phoneVerified,
		Instant from,
		Instant to,
		int page,
		int size,
		HttpServletRequest httpRequest
	) {
		if (size < 1 || size > 200) {
			throw new IllegalArgumentException("size must be between 1 and 200");
		}
		Page<AdminUserResponse> res = adminUserQueryService.search(q, status, legacyRole, emailVerified, phoneVerified, from, to, page, size);
		Long adminUserId = CurrentUser.id();
		auditService.log(adminUserId, "ADMIN_USERS_LIST", "User", null, httpRequest, Map.of(
			"page", page,
			"size", size,
			"count", res.getNumberOfElements()
		));
		return res;
	}

	public AdminUserResponse get(Long userId, HttpServletRequest httpRequest) {
		var user = adminUserQueryService.getById(userId);
		Long adminUserId = CurrentUser.id();
		auditService.log(adminUserId, "ADMIN_USER_VIEW", "User", String.valueOf(userId), httpRequest, Map.of());
		return toResponse(user);
	}

	@Transactional
	public AdminUserResponse createInternalUser(CreateInternalUserRequest request, HttpServletRequest httpRequest) {
		Long adminUserId = requireSuperUser();

		List<Long> requestedRoleIds = normalizeRoleIds(request.getRoleIds());
		if (requestedRoleIds.isEmpty()) {
			throw new IllegalArgumentException("roleIds is required");
		}
		List<AppRole> requestedRoles = resolveRolesByIds(requestedRoleIds);
		String provisionedPassword = resolveProvisionedPassword(request.getPasswordMode(), request.getPassword(), "password");
		UserRole legacyRole = request.isSuperUser() ? UserRole.ADMIN : inferLegacyRole(requestedRoles);

		User user = authService.register(request.getEmail(), request.getPhoneNumber(), provisionedPassword, request.getFirstName(), request.getLastName(),
			request.getMiddleName());
		user.setRole(legacyRole);
		user.setSuperUser(request.isSuperUser());
		user = userRepository.save(user);

		List<AppRole> assignedRoles;
		if (user.isSuperUser()) {
			assignedRoles = rbacAdminService.listRoles();
			List<String> allRoleNames = assignedRoles.stream().map(AppRole::getName).toList();
			rbacAdminService.setUserRoles(user.getId(), allRoleNames);
		} else {
			List<AppRole> rolesToAssign = requestedRoles;
			List<String> roleNamesToAssign = rolesToAssign.stream().map(AppRole::getName).toList();
			rbacAdminService.setUserRoles(user.getId(), roleNamesToAssign);
			assignedRoles = rolesToAssign;
		}
		sendPasswordEmail(user, provisionedPassword, "Your Danipay account has been created");

		auditService.log(adminUserId, "ADMIN_USER_CREATE", "User", String.valueOf(user.getId()), httpRequest, Map.of(
			"legacyRole", user.getRole().name(),
			"superUser", user.isSuperUser(),
			"passwordMode", request.getPasswordMode() == null ? PasswordProvisionMode.MANUAL.name() : request.getPasswordMode().name(),
			"roleIds", assignedRoles.stream().map(AppRole::getId).toList()
		));
		return toResponse(user);
	}

	@Transactional
	public Map<String, Object> resetPassword(Long userId, ResetUserPasswordRequest request, HttpServletRequest httpRequest) {
		if (request == null) {
			throw new IllegalArgumentException("request is required");
		}
		Long adminUserId = requireSuperUser();
		User user = authService.getUser(userId);
		String newPassword = resolveProvisionedPassword(request.getPasswordMode(), request.getNewPassword(), "newPassword");

		authService.updateUserPassword(userId, newPassword);
		sessionService.logoutAll(userId);
		sendPasswordEmail(user, newPassword, "Your Danipay password has been reset");

		auditService.log(adminUserId, "ADMIN_USER_PASSWORD_RESET", "User", String.valueOf(userId), httpRequest, Map.of(
			"passwordMode", request.getPasswordMode() == null ? PasswordProvisionMode.MANUAL.name() : request.getPasswordMode().name()
		));
		return Map.of("success", true, "message", "Password reset email sent successfully");
	}

	public StreamingResponseBody exportCsv(
		String q,
		UserStatus status,
		UserRole legacyRole,
		Boolean emailVerified,
		Boolean phoneVerified,
		Instant from,
		Instant to,
		int chunkSize,
		HttpServletRequest httpRequest
	) {
		StreamingResponseBody body = adminUserQueryService.exportCsv(q, status, legacyRole, emailVerified, phoneVerified, from, to, chunkSize);
		Long adminUserId = CurrentUser.id();
		auditService.log(adminUserId, "ADMIN_USERS_EXPORT_CSV", "User", null, httpRequest, Map.of());
		return body;
	}

	@Transactional
	public void updateStatus(Long userId, UpdateUserStatusRequest request, HttpServletRequest httpRequest) {
		if (request.getStatus() == null) {
			throw new IllegalArgumentException("status is required");
		}
		var user = adminUserAdminService.updateStatus(userId, request.getStatus());
		Long adminUserId = CurrentUser.id();
		auditService.log(adminUserId, "USER_STATUS_UPDATE", "User", String.valueOf(userId), httpRequest, Map.of(
			"status", user.getStatus().name()
		));
	}

	private List<Long> normalizeRoleIds(List<Long> roleIds) {
		Set<Long> normalized = new LinkedHashSet<>();
		if (roleIds != null) {
			for (Long id : roleIds) {
				if (id != null) {
					normalized.add(id);
				}
			}
		}
		return normalized.stream().toList();
	}

	private List<AppRole> resolveRolesByIds(List<Long> roleIds) {
		if (roleIds == null || roleIds.isEmpty()) {
			return List.of();
		}
		List<AppRole> allRoles = rbacAdminService.listRoles();
		Map<Long, AppRole> byId = new LinkedHashMap<>();
		for (AppRole role : allRoles) {
			byId.put(role.getId(), role);
		}

		List<AppRole> resolved = new java.util.ArrayList<>();
		for (Long roleId : roleIds) {
			AppRole role = byId.get(roleId);
			if (role == null) {
				throw new IllegalArgumentException("roleId not found: " + roleId);
			}
			resolved.add(role);
		}
		return resolved;
	}

	private Long requireSuperUser() {
		Long userId = CurrentUser.id();
		User actor = userRepository.findById(userId).orElseThrow(() -> new UnauthorizedException("Unauthorized"));
		if (!actor.isSuperUser()) {
			throw new UnauthorizedException("Only super admin can perform this action");
		}
		return userId;
	}

	private String resolveProvisionedPassword(PasswordProvisionMode mode, String manualPassword, String fieldName) {
		PasswordProvisionMode resolved = mode == null ? PasswordProvisionMode.MANUAL : mode;
		if (resolved == PasswordProvisionMode.AUTO) {
			return generatePassword();
		}
		if (manualPassword == null || manualPassword.isBlank()) {
			throw new IllegalArgumentException(fieldName + " is required when passwordMode is MANUAL");
		}
		return manualPassword;
	}

	private String generatePassword() {
		StringBuilder password = new StringBuilder(12);
		for (int index = 0; index < 12; index++) {
			int choice = RANDOM.nextInt(GENERATED_PASSWORD_CHARS.length());
			password.append(GENERATED_PASSWORD_CHARS.charAt(choice));
		}
		return password.toString();
	}

	private void sendPasswordEmail(User user, String password, String subject) {
		String firstName = user.getFirstName() == null || user.getFirstName().isBlank() ? "User" : user.getFirstName();
		String body = "Hello " + firstName + ",\n\n"
			+ subject + ".\n"
			+ "Login identifier: " + user.getEmail() + "\n"
			+ "Password: " + password + "\n\n"
			+ "Please change your password after login.";
		emailSender.send(user.getEmail(), subject, body);
	}

	private UserRole inferLegacyRole(List<AppRole> requestedRoles) {
		boolean hasCompliance = requestedRoles.stream().anyMatch(role -> "COMPLIANCE".equals(role.getName()));
		if (hasCompliance) {
			return UserRole.COMPLIANCE;
		}
		boolean hasOps = requestedRoles.stream().anyMatch(role -> "OPS".equals(role.getName()));
		if (hasOps) {
			return UserRole.OPS;
		}
		return UserRole.ADMIN;
	}

	private AdminUserResponse toResponse(User user) {
		List<RoleObjectResponse> roles = rbacAdminService.listUserRoles(user.getId()).stream()
			.map(UserRoleAssignment::getRole)
			.filter(role -> role != null)
			.map(role -> RoleObjectResponse.builder()
				.id(role.getId())
				.name(role.getName())
				.description(role.getDescription())
				.build())
			.toList();

		return AdminUserResponse.builder()
			.id(user.getId())
			.email(user.getEmail())
			.phoneNumber(user.getPhoneNumber())
			.firstName(user.getFirstName())
			.lastName(user.getLastName())
			.middleName(user.getMiddleName())
			.status(user.getStatus().name())
			.legacyRole(user.getRole().name())
			.superUser(user.isSuperUser())
			.roles(roles)
			.emailVerified(user.isEmailVerified())
			.phoneVerified(user.isPhoneVerified())
			.createdAt(user.getCreatedAt())
			.updatedAt(user.getUpdatedAt())
			.createdBy(user.getCreatedBy())
			.updatedBy(user.getUpdatedBy())
			.build();
	}
}
