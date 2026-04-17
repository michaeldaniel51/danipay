package com.dannycodes.danipay.security.rbac.service;

import com.dannycodes.danipay.audit.service.AuditService;
import com.dannycodes.danipay.auth.repository.UserRepository;
import com.dannycodes.danipay.common.web.UnauthorizedException;
import com.dannycodes.danipay.security.CurrentUser;
import com.dannycodes.danipay.security.rbac.dto.CreateRoleRequest;
import com.dannycodes.danipay.security.rbac.dto.PermissionResponse;
import com.dannycodes.danipay.security.rbac.dto.RoleResponse;
import com.dannycodes.danipay.security.rbac.dto.UpdateRolePermissionsRequest;
import com.dannycodes.danipay.security.rbac.dto.UpdateUserRolesRequest;
import com.dannycodes.danipay.security.rbac.dto.UserAuthoritiesResponse;
import com.dannycodes.danipay.security.rbac.entity.AppPermission;
import com.dannycodes.danipay.security.rbac.entity.AppRole;
import com.dannycodes.danipay.security.rbac.entity.UserRoleAssignment;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RbacAdminAppService {

	private final RbacAdminService rbacAdminService;
	private final RbacService rbacService;
	private final AuditService auditService;
	private final UserRepository userRepository;

	public List<PermissionResponse> permissions() {
		return rbacAdminService.listPermissions().stream().map(this::toPermission).toList();
	}

	public List<RoleResponse> roles() {
		return rbacAdminService.listRoles().stream().map(this::toRole).toList();
	}

	public RoleResponse createRole(CreateRoleRequest request, HttpServletRequest httpRequest) {
		Long adminUserId = CurrentUser.id();
		AppRole created = rbacAdminService.createRole(request.getName(), request.getDescription());
		auditService.log(adminUserId, "RBAC_ROLE_CREATE", "AppRole", String.valueOf(created.getId()), httpRequest, Map.of(
			"name", created.getName()
		));
		return toRole(created);
	}

	public RoleResponse setRolePermissions(Long roleId, UpdateRolePermissionsRequest request, HttpServletRequest httpRequest) {
		Long adminUserId = CurrentUser.id();
		AppRole updated = rbacAdminService.setRolePermissions(roleId, request.getPermissionCodes());
		auditService.log(adminUserId, "RBAC_ROLE_SET_PERMISSIONS", "AppRole", String.valueOf(updated.getId()), httpRequest, Map.of(
			"permissionsCount", updated.getPermissions().size()
		));
		return toRole(updated);
	}

	public void setUserRoles(Long userId, UpdateUserRolesRequest request, HttpServletRequest httpRequest) {
		Long adminUserId = CurrentUser.id();
		boolean isSuperUser = userRepository.findById(adminUserId).map(user -> user.isSuperUser()).orElse(false);
		if (!isSuperUser) {
			throw new UnauthorizedException("Only super admin can update user roles");
		}
		rbacAdminService.setUserRoles(userId, request.getRoleNames());
		auditService.log(adminUserId, "RBAC_USER_SET_ROLES", "User", String.valueOf(userId), httpRequest, Map.of(
			"roles", request.getRoleNames()
		));
	}

	public List<String> listUserRoles(Long userId) {
		List<UserRoleAssignment> assignments = rbacAdminService.listUserRoles(userId);
		return assignments.stream().map(a -> a.getRole().getName()).distinct().toList();
	}

	public UserAuthoritiesResponse userAuthorities(Long userId) {
		List<String> authorities = rbacService.authoritiesForUser(userId).stream()
			.map(GrantedAuthority::getAuthority)
			.sorted()
			.toList();
		return UserAuthoritiesResponse.builder()
			.userId(userId)
			.authorities(authorities)
			.build();
	}

	private PermissionResponse toPermission(AppPermission p) {
		return PermissionResponse.builder()
			.id(p.getId())
			.code(p.getCode())
			.description(p.getDescription())
			.build();
	}

	private RoleResponse toRole(AppRole r) {
		return RoleResponse.builder()
			.id(r.getId())
			.name(r.getName())
			.description(r.getDescription())
			.permissions(r.getPermissions().stream().map(AppPermission::getCode).sorted().toList())
			.build();
	}
}
