package com.dannycodes.danipay.partners.service;

import com.dannycodes.danipay.audit.service.AuditService;
import com.dannycodes.danipay.partners.dto.AssignSupervisorRequest;
import com.dannycodes.danipay.partners.dto.CreatePartnerRequest;
import com.dannycodes.danipay.partners.dto.CreateSalesOfficerRequest;
import com.dannycodes.danipay.partners.dto.CreateTeamLeadRequest;
import com.dannycodes.danipay.partners.dto.OrganizationMemberResponse;
import com.dannycodes.danipay.partners.dto.PartnerResponse;
import com.dannycodes.danipay.partners.dto.SalesOfficerResponse;
import com.dannycodes.danipay.partners.dto.TeamLeadResponse;
import com.dannycodes.danipay.partners.entity.Organization;
import com.dannycodes.danipay.partners.entity.OrganizationMember;
import com.dannycodes.danipay.security.CurrentUser;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminPartnersAppService {

	private final PartnerAdminService partnerAdminService;
	private final AuditService auditService;

	public PartnerResponse create(CreatePartnerRequest request, HttpServletRequest httpRequest) {
		Long adminUserId = CurrentUser.id();
		Organization org = partnerAdminService.createPartner(request.getName());
		auditService.log(adminUserId, "PARTNER_CREATE", "Organization", String.valueOf(org.getId()), httpRequest, Map.of());
		return PartnerResponse.builder()
			.id(org.getId())
			.name(org.getName())
			.status(org.getStatus().name())
			.createdAt(org.getCreatedAt())
			.build();
	}

	public SalesOfficerResponse createSalesOfficer(Long organizationId, CreateSalesOfficerRequest request, HttpServletRequest httpRequest) {
		Long adminUserId = CurrentUser.id();
		PartnerAdminService.SalesOfficerCreated created = partnerAdminService.createSalesOfficer(
			organizationId,
			request.getEmail(),
			request.getPhoneNumber(),
			request.getPassword(),
			request.getFirstName(),
			request.getLastName(),
			request.getMiddleName(),
			request.getTeamLeadMemberId()
		);
		auditService.log(adminUserId, "SALES_OFFICER_CREATE", "OrganizationMember", String.valueOf(created.member().getId()), httpRequest,
			Map.of("organizationId", organizationId));
		return SalesOfficerResponse.builder()
			.memberId(created.member().getId())
			.userId(created.user().getId())
			.organizationId(organizationId)
			.agentWalletId(created.agentWallet().getId())
			.supervisorMemberId(created.member().getSupervisor() == null ? null : created.member().getSupervisor().getId())
			.email(created.user().getEmail())
			.phoneNumber(created.user().getPhoneNumber())
			.role(created.user().getRole().name())
			.memberRole(created.member().getRole().name())
			.status(created.user().getStatus().name())
			.createdAt(created.user().getCreatedAt())
			.build();
	}

	public TeamLeadResponse createTeamLead(Long organizationId, CreateTeamLeadRequest request, HttpServletRequest httpRequest) {
		Long adminUserId = CurrentUser.id();
		PartnerAdminService.TeamLeadCreated created = partnerAdminService.createTeamLead(
			organizationId,
			request.getEmail(),
			request.getPhoneNumber(),
			request.getPassword(),
			request.getFirstName(),
			request.getLastName(),
			request.getMiddleName()
		);
		auditService.log(adminUserId, "TEAM_LEAD_CREATE", "OrganizationMember", String.valueOf(created.member().getId()), httpRequest,
			Map.of("organizationId", organizationId));
		return TeamLeadResponse.builder()
			.memberId(created.member().getId())
			.userId(created.user().getId())
			.organizationId(organizationId)
			.agentWalletId(created.agentWallet().getId())
			.email(created.user().getEmail())
			.phoneNumber(created.user().getPhoneNumber())
			.role(created.user().getRole().name())
			.memberRole(created.member().getRole().name())
			.status(created.user().getStatus().name())
			.createdAt(created.user().getCreatedAt())
			.build();
	}

	public SalesOfficerResponse assignSupervisor(Long organizationId, Long salesOfficerMemberId, AssignSupervisorRequest request,
		HttpServletRequest httpRequest) {
		Long adminUserId = CurrentUser.id();
		PartnerAdminService.SalesOfficerSupervisorAssigned assigned = partnerAdminService.assignSupervisor(
			organizationId, salesOfficerMemberId, request.getSupervisorMemberId());
		auditService.log(adminUserId, "SALES_OFFICER_ASSIGN_SUPERVISOR", "OrganizationMember", String.valueOf(assigned.member().getId()),
			httpRequest,
			Map.of("organizationId", organizationId, "supervisorMemberId", request.getSupervisorMemberId()));
		return SalesOfficerResponse.builder()
			.memberId(assigned.member().getId())
			.userId(assigned.user().getId())
			.organizationId(organizationId)
			.agentWalletId(assigned.agentWallet().getId())
			.supervisorMemberId(assigned.member().getSupervisor() == null ? null : assigned.member().getSupervisor().getId())
			.email(assigned.user().getEmail())
			.phoneNumber(assigned.user().getPhoneNumber())
			.role(assigned.user().getRole().name())
			.memberRole(assigned.member().getRole().name())
			.status(assigned.user().getStatus().name())
			.createdAt(assigned.user().getCreatedAt())
			.build();
	}

	public List<OrganizationMemberResponse> listMembers(Long organizationId) {
		return partnerAdminService.listMembers(organizationId).stream().map(this::toMemberResponse).toList();
	}

	public List<OrganizationMemberResponse> listSalesOfficersUnder(Long organizationId, Long teamLeadMemberId) {
		return partnerAdminService.listSalesOfficersUnder(organizationId, teamLeadMemberId).stream().map(this::toMemberResponse).toList();
	}

	private OrganizationMemberResponse toMemberResponse(OrganizationMember member) {
		return OrganizationMemberResponse.builder()
			.memberId(member.getId())
			.userId(member.getUser().getId())
			.organizationId(member.getOrganization().getId())
			.memberRole(member.getRole().name())
			.memberStatus(member.getStatus().name())
			.supervisorMemberId(member.getSupervisor() == null ? null : member.getSupervisor().getId())
			.email(member.getUser().getEmail())
			.phoneNumber(member.getUser().getPhoneNumber())
			.userRole(member.getUser().getRole().name())
			.userStatus(member.getUser().getStatus().name())
			.createdAt(member.getCreatedAt())
			.build();
	}
}
