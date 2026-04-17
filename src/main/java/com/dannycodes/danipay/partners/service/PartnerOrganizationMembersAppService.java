package com.dannycodes.danipay.partners.service;

import com.dannycodes.danipay.audit.service.AuditService;
import com.dannycodes.danipay.partners.dto.AssignSupervisorRequest;
import com.dannycodes.danipay.partners.dto.CreateOrganizationMemberRequest;
import com.dannycodes.danipay.partners.dto.OrganizationMemberCreatedResponse;
import com.dannycodes.danipay.partners.dto.OrganizationMemberResponse;
import com.dannycodes.danipay.partners.dto.UpdateOrganizationMemberRoleRequest;
import com.dannycodes.danipay.partners.entity.OrganizationMember;
import com.dannycodes.danipay.security.CurrentUser;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PartnerOrganizationMembersAppService {

	private final PartnerOrganizationService partnerOrganizationService;
	private final AuditService auditService;

	public OrganizationMemberCreatedResponse createMember(CreateOrganizationMemberRequest request, HttpServletRequest httpRequest) {
		Long actorUserId = CurrentUser.id();
		PartnerOrganizationService.MemberCreated created = partnerOrganizationService.createMember(
			actorUserId,
			request.getEmail(),
			request.getPhoneNumber(),
			request.getPassword(),
			request.getFirstName(),
			request.getLastName(),
			request.getMiddleName(),
			request.getMemberRole(),
			request.getSupervisorMemberId()
		);
		auditService.log(actorUserId, "ORG_MEMBER_CREATE", "OrganizationMember", String.valueOf(created.member().getId()), httpRequest, Map.of(
			"memberRole", created.member().getRole().name()
		));
		return OrganizationMemberCreatedResponse.builder()
			.memberId(created.member().getId())
			.userId(created.user().getId())
			.organizationId(created.member().getOrganization().getId())
			.agentWalletId(created.agentWallet().getId())
			.email(created.user().getEmail())
			.phoneNumber(created.user().getPhoneNumber())
			.userRole(created.user().getRole().name())
			.memberRole(created.member().getRole().name())
			.userStatus(created.user().getStatus().name())
			.memberStatus(created.member().getStatus().name())
			.createdAt(created.user().getCreatedAt())
			.build();
	}

	public OrganizationMemberResponse updateRole(Long memberId, UpdateOrganizationMemberRoleRequest request, HttpServletRequest httpRequest) {
		Long actorUserId = CurrentUser.id();
		OrganizationMember updated = partnerOrganizationService.updateMemberRole(actorUserId, memberId, request.getMemberRole());
		auditService.log(actorUserId, "ORG_MEMBER_ROLE_UPDATE", "OrganizationMember", String.valueOf(updated.getId()), httpRequest, Map.of(
			"memberRole", updated.getRole().name()
		));
		return toMemberResponse(updated);
	}

	public OrganizationMemberResponse updateSupervisor(Long memberId, AssignSupervisorRequest request, HttpServletRequest httpRequest) {
		Long actorUserId = CurrentUser.id();
		OrganizationMember updated = partnerOrganizationService.updateSupervisor(actorUserId, memberId, request.getSupervisorMemberId());
		auditService.log(actorUserId, "ORG_MEMBER_SUPERVISOR_UPDATE", "OrganizationMember", String.valueOf(updated.getId()), httpRequest, Map.of(
			"supervisorMemberId", request.getSupervisorMemberId()
		));
		return toMemberResponse(updated);
	}

	public List<OrganizationMemberResponse> listMembers() {
		Long actorUserId = CurrentUser.id();
		return partnerOrganizationService.listMembers(actorUserId).stream().map(this::toMemberResponse).toList();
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
