package com.dannycodes.danipay.agents.service;

import com.dannycodes.danipay.agents.dto.MyMembershipResponse;
import com.dannycodes.danipay.agents.dto.TeamMemberResponse;
import com.dannycodes.danipay.common.web.ConflictException;
import com.dannycodes.danipay.common.web.NotFoundException;
import com.dannycodes.danipay.partners.entity.OrgMemberRole;
import com.dannycodes.danipay.partners.entity.OrganizationMember;
import com.dannycodes.danipay.partners.repository.OrganizationMemberRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AgentTeamService {

	private final OrganizationMemberRepository organizationMemberRepository;

	@Transactional(readOnly = true)
	public OrganizationMember requireSingleMembership(Long userId) {
		List<OrganizationMember> memberships = organizationMemberRepository.findAllByUser_Id(userId);
		if (memberships.isEmpty()) {
			throw new NotFoundException("You are not a member of any organization");
		}
		if (memberships.size() > 1) {
			throw new ConflictException("Multiple organization memberships not supported yet");
		}
		return memberships.getFirst();
	}

	@Transactional(readOnly = true)
	public MyMembershipResponse myMembership(Long userId) {
		OrganizationMember member = requireSingleMembership(userId);
		OrganizationMember supervisor = member.getSupervisor();
		return MyMembershipResponse.builder()
			.organizationId(member.getOrganization().getId())
			.organizationName(member.getOrganization().getName())
			.memberId(member.getId())
			.memberRole(member.getRole().name())
			.memberStatus(member.getStatus().name())
			.supervisorMemberId(supervisor == null ? null : supervisor.getId())
			.supervisorEmail(supervisor == null ? null : supervisor.getUser().getEmail())
			.supervisorPhoneNumber(supervisor == null ? null : supervisor.getUser().getPhoneNumber())
			.build();
	}

	@Transactional(readOnly = true)
	public List<TeamMemberResponse> mySubordinates(Long userId) {
		OrganizationMember me = requireSingleMembership(userId);
		if (!(me.getRole() == OrgMemberRole.TEAM_LEAD || me.getRole() == OrgMemberRole.ADMIN || me.getRole() == OrgMemberRole.OWNER)) {
			throw new ConflictException("Only TEAM_LEAD/ADMIN/OWNER can view subordinates");
		}
		return organizationMemberRepository.findAllByOrganization_IdAndSupervisor_Id(me.getOrganization().getId(), me.getId())
			.stream()
			.map(member -> TeamMemberResponse.builder()
				.memberId(member.getId())
				.userId(member.getUser().getId())
				.email(member.getUser().getEmail())
				.phoneNumber(member.getUser().getPhoneNumber())
				.memberRole(member.getRole().name())
				.memberStatus(member.getStatus().name())
				.build())
			.toList();
	}
}

