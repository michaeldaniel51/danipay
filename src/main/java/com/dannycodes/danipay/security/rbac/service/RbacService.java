package com.dannycodes.danipay.security.rbac.service;

import static com.dannycodes.danipay.security.rbac.RbacConstants.PERM_PREFIX;
import static com.dannycodes.danipay.security.rbac.RbacConstants.ROLE_PREFIX;

import com.dannycodes.danipay.auth.entity.User;
import com.dannycodes.danipay.auth.repository.UserRepository;
import com.dannycodes.danipay.common.web.NotFoundException;
import com.dannycodes.danipay.security.rbac.entity.AppPermission;
import com.dannycodes.danipay.security.rbac.entity.AppRole;
import com.dannycodes.danipay.security.rbac.entity.UserRoleAssignment;
import com.dannycodes.danipay.security.rbac.repository.AppRoleRepository;
import com.dannycodes.danipay.security.rbac.repository.UserRoleAssignmentRepository;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RbacService {

	private final UserRoleAssignmentRepository userRoleAssignmentRepository;
	private final AppRoleRepository appRoleRepository;
	private final UserRepository userRepository;

	@Transactional(readOnly = true)
	public List<GrantedAuthority> authoritiesForUser(Long userId) {
		Set<String> authorities = new LinkedHashSet<>();

		List<UserRoleAssignment> assignments = userRoleAssignmentRepository.findAllByUser_Id(userId);
		for (UserRoleAssignment assignment : assignments) {
			AppRole role = assignment.getRole();
			if (role != null) {
				authorities.add(ROLE_PREFIX + role.getName());
				if (role.getPermissions() != null) {
					for (AppPermission permission : role.getPermissions()) {
						authorities.add(PERM_PREFIX + permission.getCode());
					}
				}
			}
		}

		if (authorities.isEmpty()) {
			User user = userRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found: " + userId));
			authorities.add(ROLE_PREFIX + user.getRole().name());
		}

		return authorities.stream().map(auth -> (GrantedAuthority) new SimpleGrantedAuthority(auth)).toList();
	}

	@Transactional
	public void ensureUserHasRole(Long userId, String roleName) {
		if (roleName == null || roleName.isBlank()) {
			throw new IllegalArgumentException("roleName is required");
		}
		User user = userRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found: " + userId));
		AppRole role = appRoleRepository.findByName(roleName)
			.orElseThrow(() -> new NotFoundException("Role not found: " + roleName));

		boolean already = userRoleAssignmentRepository.findAllByUser_Id(userId).stream().anyMatch(a -> a.getRole().getName().equals(roleName));
		if (already) {
			return;
		}
		userRoleAssignmentRepository.save(UserRoleAssignment.builder().user(user).role(role).build());
	}
}
