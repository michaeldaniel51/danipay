package com.dannycodes.danipay.partners.service;

import com.dannycodes.danipay.auth.entity.User;
import com.dannycodes.danipay.auth.entity.UserRole;
import com.dannycodes.danipay.auth.repository.UserRepository;
import com.dannycodes.danipay.auth.service.AuthService;
import com.dannycodes.danipay.common.web.ConflictException;
import com.dannycodes.danipay.common.web.NotFoundException;
import com.dannycodes.danipay.compliance.entity.CustomerProfile;
import com.dannycodes.danipay.compliance.entity.KycTier;
import com.dannycodes.danipay.compliance.repository.CustomerProfileRepository;
import com.dannycodes.danipay.partners.entity.OrgMemberRole;
import com.dannycodes.danipay.partners.entity.OrgMemberStatus;
import com.dannycodes.danipay.partners.entity.OrganizationMember;
import com.dannycodes.danipay.partners.repository.OrganizationMemberRepository;
import com.dannycodes.danipay.security.rbac.service.RbacService;
import com.dannycodes.danipay.verification.service.OtpService;
import com.dannycodes.danipay.wallet.entity.Wallet;
import com.dannycodes.danipay.wallet.service.WalletEngineService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PartnerOrganizationService {

	private final OrganizationMemberRepository organizationMemberRepository;
	private final AuthService authService;
	private final UserRepository userRepository;
	private final CustomerProfileRepository customerProfileRepository;
	private final WalletEngineService walletEngineService;
	private final OtpService otpService;
	private final RbacService rbacService;

	@Transactional(readOnly = true)
	public OrganizationMember requireActorMembership(Long actorUserId) {
		List<OrganizationMember> memberships = organizationMemberRepository.findAllByUser_Id(actorUserId);
		if (memberships.isEmpty()) {
			throw new NotFoundException("You are not a member of any organization");
		}
		if (memberships.size() > 1) {
			throw new ConflictException("Multiple organization memberships not supported yet");
		}
		return memberships.getFirst();
	}

	private void requireOrgAdmin(OrganizationMember actorMember) {
		if (!(actorMember.getRole() == OrgMemberRole.ADMIN || actorMember.getRole() == OrgMemberRole.OWNER)) {
			throw new ConflictException("Only organization ADMIN/OWNER can manage members");
		}
	}

	@Transactional(readOnly = true)
	public OrganizationMember requireOrgAdminActor(Long actorUserId) {
		OrganizationMember actor = requireActorMembership(actorUserId);
		requireOrgAdmin(actor);
		return actor;
	}

	@Transactional
	public MemberCreated createMember(Long actorUserId, String email, String phoneNumber, String password, String firstName, String lastName,
		String middleName, OrgMemberRole memberRole, Long supervisorMemberId) {
		OrganizationMember actorMember = requireActorMembership(actorUserId);
		requireOrgAdmin(actorMember);

		if (memberRole == null) {
			throw new IllegalArgumentException("memberRole is required");
		}

		if (memberRole == OrgMemberRole.OWNER) {
			throw new IllegalArgumentException("Cannot create OWNER");
		}
		if (memberRole == OrgMemberRole.ADMIN && actorMember.getRole() != OrgMemberRole.OWNER) {
			throw new ConflictException("Only OWNER can create an ADMIN");
		}

		String normalizedFirstName = requireName(firstName, "firstName");
		String normalizedLastName = requireName(lastName, "lastName");
		String normalizedMiddleName = optionalName(middleName);

		OrganizationMember supervisor = null;
		if (supervisorMemberId != null) {
			supervisor = organizationMemberRepository.findByIdAndOrganization_Id(supervisorMemberId, actorMember.getOrganization().getId())
				.orElseThrow(() -> new NotFoundException("Supervisor member not found: " + supervisorMemberId));
			if (!(supervisor.getRole() == OrgMemberRole.TEAM_LEAD || supervisor.getRole() == OrgMemberRole.ADMIN
				|| supervisor.getRole() == OrgMemberRole.OWNER)) {
				throw new IllegalArgumentException("supervisor must be TEAM_LEAD/ADMIN/OWNER");
			}
		}

		User user = authService.register(email, phoneNumber, password, normalizedFirstName, normalizedLastName, normalizedMiddleName);
		user.setRole(UserRole.AGENT);
		userRepository.save(user);
		rbacService.ensureUserHasRole(user.getId(), "AGENT");

		customerProfileRepository.save(CustomerProfile.builder()
			.subjectId(user.getId())
			.tier(KycTier.TIER_1)
			.firstName(normalizedFirstName)
			.lastName(normalizedLastName)
			.middleName(normalizedMiddleName)
			.pep(false)
			.build());

		OrganizationMember member = organizationMemberRepository.save(OrganizationMember.builder()
			.organization(actorMember.getOrganization())
			.user(user)
			.role(memberRole)
			.status(OrgMemberStatus.ACTIVE)
			.supervisor(supervisor)
			.build());

		Wallet agentWallet = walletEngineService.createAgentWallet(user.getId(), "NGN");
		otpService.sendVerificationOtps(user.getId());

		return new MemberCreated(user, member, agentWallet);
	}

	@Transactional
	public OrganizationMember updateMemberRole(Long actorUserId, Long memberId, OrgMemberRole memberRole) {
		OrganizationMember actorMember = requireActorMembership(actorUserId);
		requireOrgAdmin(actorMember);

		if (memberRole == null) {
			throw new IllegalArgumentException("memberRole is required");
		}
		if (memberRole == OrgMemberRole.OWNER) {
			throw new IllegalArgumentException("Cannot assign OWNER");
		}
		if (memberRole == OrgMemberRole.ADMIN && actorMember.getRole() != OrgMemberRole.OWNER) {
			throw new ConflictException("Only OWNER can assign ADMIN");
		}

		OrganizationMember member = organizationMemberRepository.findByIdAndOrganization_Id(memberId, actorMember.getOrganization().getId())
			.orElseThrow(() -> new NotFoundException("Member not found: " + memberId));
		member.setRole(memberRole);
		organizationMemberRepository.save(member);
		return organizationMemberRepository.findByIdAndOrganizationIdWithDetails(memberId, actorMember.getOrganization().getId())
			.orElseThrow(() -> new NotFoundException("Member not found: " + memberId));
	}

	@Transactional
	public OrganizationMember updateSupervisor(Long actorUserId, Long memberId, Long supervisorMemberId) {
		OrganizationMember actorMember = requireActorMembership(actorUserId);
		requireOrgAdmin(actorMember);

		OrganizationMember member = organizationMemberRepository.findByIdAndOrganization_Id(memberId, actorMember.getOrganization().getId())
			.orElseThrow(() -> new NotFoundException("Member not found: " + memberId));

		OrganizationMember supervisor = null;
		if (supervisorMemberId != null) {
			supervisor = organizationMemberRepository.findByIdAndOrganization_Id(supervisorMemberId, actorMember.getOrganization().getId())
				.orElseThrow(() -> new NotFoundException("Supervisor member not found: " + supervisorMemberId));
			if (member.getId().equals(supervisor.getId())) {
				throw new IllegalArgumentException("Member cannot supervise themselves");
			}
			if (!(supervisor.getRole() == OrgMemberRole.TEAM_LEAD || supervisor.getRole() == OrgMemberRole.ADMIN
				|| supervisor.getRole() == OrgMemberRole.OWNER)) {
				throw new IllegalArgumentException("supervisor must be TEAM_LEAD/ADMIN/OWNER");
			}
		}

		member.setSupervisor(supervisor);
		organizationMemberRepository.save(member);
		return organizationMemberRepository.findByIdAndOrganizationIdWithDetails(memberId, actorMember.getOrganization().getId())
			.orElseThrow(() -> new NotFoundException("Member not found: " + memberId));
	}

	@Transactional(readOnly = true)
	public List<OrganizationMember> listMembers(Long actorUserId) {
		OrganizationMember actorMember = requireActorMembership(actorUserId);
		requireOrgAdmin(actorMember);
		return organizationMemberRepository.findAllByOrganizationIdWithDetails(actorMember.getOrganization().getId());
	}

	public record MemberCreated(User user, OrganizationMember member, Wallet agentWallet) {
	}

	private String requireName(String value, String fieldName) {
		if (value == null || value.isBlank()) {
			throw new IllegalArgumentException(fieldName + " is required");
		}
		return value.trim();
	}

	private String optionalName(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}
		return value.trim();
	}
}
