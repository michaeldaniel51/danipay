package com.dannycodes.danipay.security.rbac.bootstrap;

import com.dannycodes.danipay.auth.entity.User;
import com.dannycodes.danipay.auth.entity.UserRole;
import com.dannycodes.danipay.auth.entity.UserStatus;
import com.dannycodes.danipay.auth.repository.UserRepository;
import com.dannycodes.danipay.auth.service.PasswordHasher;
import com.dannycodes.danipay.security.rbac.RbacPermission;
import com.dannycodes.danipay.security.rbac.entity.AppPermission;
import com.dannycodes.danipay.security.rbac.entity.AppRole;
import com.dannycodes.danipay.security.rbac.entity.UserRoleAssignment;
import com.dannycodes.danipay.security.rbac.repository.AppPermissionRepository;
import com.dannycodes.danipay.security.rbac.repository.AppRoleRepository;
import com.dannycodes.danipay.security.rbac.repository.UserRoleAssignmentRepository;
import java.time.Instant;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class RbacBootstrap implements ApplicationRunner {

	private final AppPermissionRepository permissionRepository;
	private final AppRoleRepository roleRepository;
	private final UserRoleAssignmentRepository userRoleAssignmentRepository;
	private final UserRepository userRepository;
	private final PasswordHasher passwordHasher;

	@Value("${danipay.bootstrap.superAdmin.enabled:false}")
	private boolean superAdminEnabled;

	@Value("${danipay.bootstrap.superAdmin.identifier:}")
	private String superAdminIdentifier;

	@Value("${danipay.bootstrap.superAdmin.phoneNumber:}")
	private String superAdminPhoneNumber;

	@Value("${danipay.bootstrap.superAdmin.password:}")
	private String superAdminPassword;

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		Map<String, String> perms = new LinkedHashMap<>();
		perms.put(RbacPermission.SECURITY_ADMIN, "Manage roles, permissions and assignments");
		perms.put(RbacPermission.AUDIT_VIEW, "View audit logs");
		perms.put(RbacPermission.USER_READ, "View users and user details");
		perms.put(RbacPermission.USER_STATUS_UPDATE, "Activate/deactivate users");
		perms.put(RbacPermission.PARTNER_MANAGE, "Manage partner organizations");
		perms.put(RbacPermission.WALLET_VIEW_ANY, "View any wallet");
		perms.put(RbacPermission.WALLET_ADJUST, "Manually credit/debit wallets");
		perms.put(RbacPermission.WALLET_STATUS_UPDATE, "Suspend/close/reactivate wallets");
		perms.put(RbacPermission.TRANSACTION_VIEW_ANY, "View any transaction");
		perms.put(RbacPermission.REPORT_VIEW, "View reports");
		perms.put(RbacPermission.KYC_VIEW_ANY, "View KYC records");
		perms.put(RbacPermission.KYC_DECIDE, "Approve/reject KYC/tier upgrades");
		perms.put(RbacPermission.APPROVAL_VIEW, "View pending approvals");
		perms.put(RbacPermission.APPROVAL_CREATE, "Create maker-checker approval requests");
		perms.put(RbacPermission.APPROVAL_DECIDE, "Approve/reject maker-checker requests");

		Map<String, Set<String>> roles = new LinkedHashMap<>();
		roles.put("CUSTOMER", Set.of());
		roles.put("AGENT", Set.of());
		roles.put("SUPPORT", Set.of(RbacPermission.USER_READ, RbacPermission.TRANSACTION_VIEW_ANY, RbacPermission.WALLET_VIEW_ANY));
		roles.put("AUDITOR", Set.of(RbacPermission.AUDIT_VIEW, RbacPermission.USER_READ, RbacPermission.TRANSACTION_VIEW_ANY,
			RbacPermission.REPORT_VIEW));
		roles.put("FINANCE", Set.of(RbacPermission.TRANSACTION_VIEW_ANY, RbacPermission.REPORT_VIEW, RbacPermission.WALLET_VIEW_ANY));
		roles.put("OPS", Set.of(RbacPermission.USER_READ, RbacPermission.TRANSACTION_VIEW_ANY, RbacPermission.WALLET_VIEW_ANY,
			RbacPermission.APPROVAL_VIEW, RbacPermission.APPROVAL_CREATE, RbacPermission.REPORT_VIEW));
		roles.put("COMPLIANCE", Set.of(RbacPermission.USER_READ, RbacPermission.KYC_VIEW_ANY, RbacPermission.KYC_DECIDE,
			RbacPermission.APPROVAL_VIEW, RbacPermission.APPROVAL_CREATE, RbacPermission.APPROVAL_DECIDE, RbacPermission.AUDIT_VIEW));
		roles.put("ADMIN", Set.of(
			RbacPermission.SECURITY_ADMIN,
			RbacPermission.AUDIT_VIEW,
			RbacPermission.USER_READ,
			RbacPermission.USER_STATUS_UPDATE,
			RbacPermission.PARTNER_MANAGE,
			RbacPermission.WALLET_VIEW_ANY,
			RbacPermission.WALLET_ADJUST,
			RbacPermission.WALLET_STATUS_UPDATE,
			RbacPermission.TRANSACTION_VIEW_ANY,
			RbacPermission.REPORT_VIEW,
			RbacPermission.KYC_VIEW_ANY,
			RbacPermission.KYC_DECIDE,
			RbacPermission.APPROVAL_VIEW,
			RbacPermission.APPROVAL_CREATE,
			RbacPermission.APPROVAL_DECIDE
		));

		Map<String, AppPermission> savedPerms = new LinkedHashMap<>();
		for (var entry : perms.entrySet()) {
			String code = entry.getKey();
			String description = entry.getValue();
			AppPermission perm = permissionRepository.findByCode(code).orElse(null);
			if (perm == null) {
				perm = permissionRepository.save(AppPermission.builder().code(code).description(description).build());
			} else if (!description.equals(perm.getDescription())) {
				perm.setDescription(description);
				permissionRepository.save(perm);
			}
			savedPerms.put(code, perm);
		}

		for (var entry : roles.entrySet()) {
			String roleName = entry.getKey();
			Set<String> permCodes = entry.getValue();

			AppRole role = roleRepository.findByName(roleName).orElse(null);
			if (role == null) {
				role = roleRepository.save(AppRole.builder().name(roleName).description(roleName + " role").build());

				Set<AppPermission> desired = new LinkedHashSet<>();
				for (String code : permCodes) {
					AppPermission p = savedPerms.get(code);
					if (p != null) {
						desired.add(p);
					}
				}
				role.getPermissions().clear();
				role.getPermissions().addAll(desired);
				roleRepository.save(role);
			} else if ((role.getPermissions() == null || role.getPermissions().isEmpty()) && permCodes != null && !permCodes.isEmpty()) {
				Set<AppPermission> desired = new LinkedHashSet<>();
				for (String code : permCodes) {
					AppPermission p = savedPerms.get(code);
					if (p != null) {
						desired.add(p);
					}
				}
				role.getPermissions().clear();
				role.getPermissions().addAll(desired);
				roleRepository.save(role);
			}
		}

		seedDefaultSuperAdmin();

		for (User user : userRepository.findAll()) {
			if (user.isSuperUser()) {
				grantAllRoles(user);
				continue;
			}
			String roleName = mapLegacyRole(user.getRole());
			AppRole role = roleRepository.findByName(roleName).orElse(null);
			if (role == null) {
				continue;
			}
			boolean has = userRoleAssignmentRepository.findAllByUser_Id(user.getId()).stream().anyMatch(a -> a.getRole().getName().equals(roleName));
			if (!has) {
				userRoleAssignmentRepository.save(UserRoleAssignment.builder().user(user).role(role).build());
			}
		}
	}

	private void seedDefaultSuperAdmin() {
		if (!superAdminEnabled) {
			return;
		}

		String identifier = superAdminIdentifier == null ? "" : superAdminIdentifier.trim();
		String phoneNumber = superAdminPhoneNumber == null ? "" : superAdminPhoneNumber.trim();
		String password = superAdminPassword == null ? "" : superAdminPassword;
		if (identifier.isBlank() || phoneNumber.isBlank() || password.isBlank()) {
			throw new IllegalStateException("super admin bootstrap properties must not be blank");
		}

		User byIdentifier = userRepository.findByEmailIgnoreCase(identifier).orElse(null);
		User byPhone = userRepository.findByPhoneNumber(phoneNumber).orElse(null);
		if (byIdentifier != null && byPhone != null && !byIdentifier.getId().equals(byPhone.getId())) {
			throw new IllegalStateException("super admin identifier and phoneNumber belong to different users");
		}

		User adminUser = byIdentifier != null ? byIdentifier : byPhone;
		if (adminUser == null) {
			PasswordHasher.SaltAndHash sh = passwordHasher.hash(password.toCharArray());
			Instant now = Instant.now();
			adminUser = userRepository.save(User.builder()
				.email(identifier.toLowerCase())
				.phoneNumber(phoneNumber)
				.firstName("System")
				.lastName("Admin")
				.passwordSalt(sh.getSaltBase64())
				.passwordHash(sh.getHashBase64())
				.status(UserStatus.ACTIVE)
				.role(UserRole.ADMIN)
				.emailVerified(true)
				.phoneVerified(true)
				.superUser(true)
				.emailVerifiedAt(now)
				.phoneVerifiedAt(now)
				.build());
		}
		else {
			boolean changed = false;
			if (adminUser.getRole() != UserRole.ADMIN) {
				adminUser.setRole(UserRole.ADMIN);
				changed = true;
			}
			if (adminUser.getStatus() != UserStatus.ACTIVE) {
				adminUser.setStatus(UserStatus.ACTIVE);
				changed = true;
			}
			if (!adminUser.isEmailVerified()) {
				adminUser.setEmailVerified(true);
				adminUser.setEmailVerifiedAt(Instant.now());
				changed = true;
			}
			if (!adminUser.isPhoneVerified()) {
				adminUser.setPhoneVerified(true);
				adminUser.setPhoneVerifiedAt(Instant.now());
				changed = true;
			}
			if (!adminUser.isSuperUser()) {
				adminUser.setSuperUser(true);
				changed = true;
			}
			if (adminUser.getFirstName() == null || adminUser.getFirstName().isBlank()) {
				adminUser.setFirstName("System");
				changed = true;
			}
			if (adminUser.getLastName() == null || adminUser.getLastName().isBlank()) {
				adminUser.setLastName("Admin");
				changed = true;
			}
			if (changed) {
				adminUser = userRepository.save(adminUser);
			}
		}

		grantAllRoles(adminUser);
	}

	private void grantAllRoles(User user) {
		List<AppRole> allRoles = roleRepository.findAllBy();
		Set<String> assignedRoles = new HashSet<>();
		for (UserRoleAssignment assignment : userRoleAssignmentRepository.findAllByUser_Id(user.getId())) {
			assignedRoles.add(assignment.getRole().getName());
		}
		for (AppRole role : allRoles) {
			if (assignedRoles.contains(role.getName())) {
				continue;
			}
			userRoleAssignmentRepository.save(UserRoleAssignment.builder().user(user).role(role).build());
		}
	}

	private String mapLegacyRole(UserRole legacy) {
		if (legacy == null) {
			return "CUSTOMER";
		}
		return switch (legacy) {
			case USER -> "CUSTOMER";
			case AGENT -> "AGENT";
			case ADMIN -> "ADMIN";
			case OPS -> "OPS";
			case COMPLIANCE -> "COMPLIANCE";
		};
	}
}
