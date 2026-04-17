package com.dannycodes.danipay.security.rbac.service;

import com.dannycodes.danipay.auth.entity.User;
import com.dannycodes.danipay.auth.repository.UserRepository;
import com.dannycodes.danipay.common.web.ConflictException;
import com.dannycodes.danipay.common.web.NotFoundException;
import com.dannycodes.danipay.security.rbac.entity.AppPermission;
import com.dannycodes.danipay.security.rbac.entity.AppRole;
import com.dannycodes.danipay.security.rbac.entity.UserRoleAssignment;
import com.dannycodes.danipay.security.rbac.repository.AppPermissionRepository;
import com.dannycodes.danipay.security.rbac.repository.AppRoleRepository;
import com.dannycodes.danipay.security.rbac.repository.UserRoleAssignmentRepository;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RbacAdminService {

	private final AppRoleRepository appRoleRepository;
	private final AppPermissionRepository appPermissionRepository;
	private final UserRoleAssignmentRepository userRoleAssignmentRepository;
	private final UserRepository userRepository;

	@Transactional(readOnly = true)
	public List<AppPermission> listPermissions() {
		return appPermissionRepository.findAll();
	}

	@Transactional(readOnly = true)
	public List<AppRole> listRoles() {
		return appRoleRepository.findAllBy();
	}

	@Transactional
	public AppRole createRole(String name, String description) {
		if (name == null || name.isBlank()) {
			throw new IllegalArgumentException("name is required");
		}
		String normalized = name.trim().toUpperCase();
		if (normalized.length() > 40) {
			throw new IllegalArgumentException("name is too long");
		}
		if (description == null || description.isBlank()) {
			throw new IllegalArgumentException("description is required");
		}
		try {
			return appRoleRepository.save(AppRole.builder().name(normalized).description(description.trim()).build());
		} catch (DataIntegrityViolationException e) {
			throw new ConflictException("role already exists: " + normalized);
		}
	}

	@Transactional
	public AppRole setRolePermissions(Long roleId, List<String> permissionCodes) {
		AppRole role = appRoleRepository.findById(roleId).orElseThrow(() -> new NotFoundException("Role not found: " + roleId));

		Set<AppPermission> perms = new LinkedHashSet<>();
		if (permissionCodes != null) {
			for (String codeRaw : permissionCodes) {
				if (codeRaw == null || codeRaw.isBlank()) {
					continue;
				}
				String code = codeRaw.trim().toUpperCase();
				AppPermission permission = appPermissionRepository.findByCode(code)
					.orElseThrow(() -> new NotFoundException("Permission not found: " + code));
				perms.add(permission);
			}
		}

		role.getPermissions().clear();
		role.getPermissions().addAll(perms);
		return appRoleRepository.save(role);
	}

	@Transactional
	public void setUserRoles(Long userId, List<String> roleNames) {
		User user = userRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found: " + userId));

		Set<AppRole> roles = new LinkedHashSet<>();
		if (roleNames != null) {
			for (String roleNameRaw : roleNames) {
				if (roleNameRaw == null || roleNameRaw.isBlank()) {
					continue;
				}
				String roleName = roleNameRaw.trim().toUpperCase();
				AppRole role = appRoleRepository.findByName(roleName).orElseThrow(() -> new NotFoundException("Role not found: " + roleName));
				roles.add(role);
			}
		}

		userRoleAssignmentRepository.deleteAllByUser_Id(userId);
		for (AppRole role : roles) {
			userRoleAssignmentRepository.save(UserRoleAssignment.builder().user(user).role(role).build());
		}
	}

	@Transactional(readOnly = true)
	public List<UserRoleAssignment> listUserRoles(Long userId) {
		return userRoleAssignmentRepository.findAllByUser_Id(userId);
	}
}
