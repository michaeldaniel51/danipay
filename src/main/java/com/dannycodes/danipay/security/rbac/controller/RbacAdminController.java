package com.dannycodes.danipay.security.rbac.controller;

import com.dannycodes.danipay.security.rbac.dto.CreateRoleRequest;
import com.dannycodes.danipay.security.rbac.dto.PermissionResponse;
import com.dannycodes.danipay.security.rbac.dto.RoleResponse;
import com.dannycodes.danipay.security.rbac.dto.UpdateRolePermissionsRequest;
import com.dannycodes.danipay.security.rbac.dto.UserAuthoritiesResponse;
import com.dannycodes.danipay.security.rbac.dto.UpdateUserRolesRequest;
import com.dannycodes.danipay.security.rbac.service.RbacAdminAppService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/security")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('PERM_SECURITY_ADMIN')")
public class RbacAdminController {

	private final RbacAdminAppService rbacAdminAppService;

	@GetMapping("/permissions")
	public List<PermissionResponse> permissions() {
		return rbacAdminAppService.permissions();
	}

	@GetMapping("/roles")
	public List<RoleResponse> roles() {
		return rbacAdminAppService.roles();
	}

	@PostMapping("/roles")
	public RoleResponse createRole(@RequestBody CreateRoleRequest request, HttpServletRequest httpRequest) {
		return rbacAdminAppService.createRole(request, httpRequest);
	}

	@PutMapping("/roles/{roleId}/permissions")
	public RoleResponse setRolePermissions(@PathVariable Long roleId, @RequestBody UpdateRolePermissionsRequest request,
		HttpServletRequest httpRequest) {
		return rbacAdminAppService.setRolePermissions(roleId, request, httpRequest);
	}

	@PutMapping("/users/{userId}/roles")
	public void setUserRoles(@PathVariable Long userId, @RequestBody UpdateUserRolesRequest request, HttpServletRequest httpRequest) {
		rbacAdminAppService.setUserRoles(userId, request, httpRequest);
	}

	@GetMapping("/users/{userId}/roles")
	public List<String> listUserRoles(@PathVariable Long userId) {
		return rbacAdminAppService.listUserRoles(userId);
	}

	@GetMapping("/users/{userId}/authorities")
	public UserAuthoritiesResponse userAuthorities(@PathVariable Long userId) {
		return rbacAdminAppService.userAuthorities(userId);
	}
}
