package com.dannycodes.danipay.partners.service;

import com.dannycodes.danipay.auth.entity.User;
import com.dannycodes.danipay.auth.entity.UserRole;
import com.dannycodes.danipay.auth.repository.UserRepository;
import com.dannycodes.danipay.auth.service.AuthService;
import com.dannycodes.danipay.compliance.entity.CustomerProfile;
import com.dannycodes.danipay.compliance.entity.KycTier;
import com.dannycodes.danipay.compliance.repository.CustomerProfileRepository;
import com.dannycodes.danipay.partners.entity.OrgMemberRole;
import com.dannycodes.danipay.partners.entity.OrgMemberStatus;
import com.dannycodes.danipay.partners.entity.Organization;
import com.dannycodes.danipay.partners.entity.OrganizationStatus;
import com.dannycodes.danipay.partners.entity.OrganizationType;
import com.dannycodes.danipay.partners.entity.OrganizationMember;
import com.dannycodes.danipay.partners.repository.OrganizationMemberRepository;
import com.dannycodes.danipay.partners.repository.OrganizationRepository;
import java.util.List;
import com.dannycodes.danipay.verification.service.OtpService;
import com.dannycodes.danipay.wallet.entity.Wallet;
import com.dannycodes.danipay.wallet.service.WalletEngineService;
import com.dannycodes.danipay.security.rbac.service.RbacService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PartnerAdminService {

	private final OrganizationRepository organizationRepository;
	private final OrganizationMemberRepository organizationMemberRepository;
	private final AuthService authService;
	private final UserRepository userRepository;
	private final CustomerProfileRepository customerProfileRepository;
	private final WalletEngineService walletEngineService;
	private final OtpService otpService;
	private final RbacService rbacService;

	@Transactional
	public Organization createPartner(String name) {
		if (name == null || name.isBlank()) {
			throw new IllegalArgumentException("name is required");
		}
		return organizationRepository.save(Organization.builder()
			.type(OrganizationType.PARTNER)
			.name(name)
			.status(OrganizationStatus.ACTIVE)
			.build());
	}

	@Transactional
	public SalesOfficerCreated createSalesOfficer(Long organizationId, String email, String phoneNumber, String password, String firstName,
		String lastName, String middleName, Long teamLeadMemberId) {
		Organization org = organizationRepository.findById(organizationId)
			.orElseThrow(() -> new com.dannycodes.danipay.common.web.NotFoundException("Organization not found: " + organizationId));

		String normalizedFirstName = requireName(firstName, "firstName");
		String normalizedLastName = requireName(lastName, "lastName");
		String normalizedMiddleName = optionalName(middleName);

		OrganizationMember supervisor = null;
		if (teamLeadMemberId != null) {
			supervisor = organizationMemberRepository.findByIdAndOrganization_Id(teamLeadMemberId, organizationId)
				.orElseThrow(() -> new com.dannycodes.danipay.common.web.NotFoundException(
					"Supervisor member not found: " + teamLeadMemberId + " in org " + organizationId));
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
			.organization(org)
			.user(user)
			.role(OrgMemberRole.SALES_OFFICER)
			.status(OrgMemberStatus.ACTIVE)
			.supervisor(supervisor)
			.build());

		Wallet agentWallet = walletEngineService.createAgentWallet(user.getId(), "NGN");
		otpService.sendVerificationOtps(user.getId());

		return new SalesOfficerCreated(user, member, agentWallet);
	}

	public record SalesOfficerCreated(User user, OrganizationMember member, Wallet agentWallet) {
	}

	@Transactional
	public TeamLeadCreated createTeamLead(Long organizationId, String email, String phoneNumber, String password, String firstName,
		String lastName, String middleName) {
		Organization org = organizationRepository.findById(organizationId)
			.orElseThrow(() -> new com.dannycodes.danipay.common.web.NotFoundException("Organization not found: " + organizationId));

		String normalizedFirstName = requireName(firstName, "firstName");
		String normalizedLastName = requireName(lastName, "lastName");
		String normalizedMiddleName = optionalName(middleName);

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
			.organization(org)
			.user(user)
			.role(OrgMemberRole.TEAM_LEAD)
			.status(OrgMemberStatus.ACTIVE)
			.build());

		Wallet agentWallet = walletEngineService.createAgentWallet(user.getId(), "NGN");
		otpService.sendVerificationOtps(user.getId());

		return new TeamLeadCreated(user, member, agentWallet);
	}

	@Transactional
	public SalesOfficerSupervisorAssigned assignSupervisor(Long organizationId, Long salesOfficerMemberId, Long supervisorMemberId) {
		OrganizationMember salesOfficer = organizationMemberRepository.findByIdAndOrganization_Id(salesOfficerMemberId, organizationId)
			.orElseThrow(() -> new com.dannycodes.danipay.common.web.NotFoundException(
				"Member not found: " + salesOfficerMemberId + " in org " + organizationId));

		if (salesOfficer.getRole() != OrgMemberRole.SALES_OFFICER) {
			throw new IllegalArgumentException("Only SALES_OFFICER members can be assigned a supervisor");
		}

		OrganizationMember supervisor = organizationMemberRepository.findByIdAndOrganization_Id(supervisorMemberId, organizationId)
			.orElseThrow(() -> new com.dannycodes.danipay.common.web.NotFoundException(
				"Supervisor member not found: " + supervisorMemberId + " in org " + organizationId));

		if (salesOfficer.getId().equals(supervisor.getId())) {
			throw new IllegalArgumentException("Member cannot supervise themselves");
		}

		if (!(supervisor.getRole() == OrgMemberRole.TEAM_LEAD || supervisor.getRole() == OrgMemberRole.ADMIN
			|| supervisor.getRole() == OrgMemberRole.OWNER)) {
			throw new IllegalArgumentException("supervisor must be TEAM_LEAD/ADMIN/OWNER");
		}

		salesOfficer.setSupervisor(supervisor);
		OrganizationMember saved = organizationMemberRepository.save(salesOfficer);
		OrganizationMember hydrated = organizationMemberRepository.findByIdAndOrganizationIdWithDetails(saved.getId(), organizationId)
			.orElse(saved);
		Wallet agentWallet = walletEngineService.createAgentWallet(saved.getUser().getId(), "NGN");
		return new SalesOfficerSupervisorAssigned(hydrated.getUser(), hydrated, agentWallet);
	}

	public record TeamLeadCreated(User user, OrganizationMember member, Wallet agentWallet) {
	}

	public record SalesOfficerSupervisorAssigned(User user, OrganizationMember member, Wallet agentWallet) {
	}

	@Transactional(readOnly = true)
	public List<OrganizationMember> listMembers(Long organizationId) {
		return organizationMemberRepository.findAllByOrganizationIdWithDetails(organizationId);
	}

	@Transactional(readOnly = true)
	public List<OrganizationMember> listSalesOfficersUnder(Long organizationId, Long supervisorMemberId) {
		return organizationMemberRepository.findAllByOrganizationIdAndSupervisorIdWithDetails(organizationId, supervisorMemberId);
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
