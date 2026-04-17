package com.dannycodes.danipay.partners.controller;

import com.dannycodes.danipay.partners.dto.AssignSupervisorRequest;
import com.dannycodes.danipay.partners.dto.CreateOrganizationMemberRequest;
import com.dannycodes.danipay.partners.dto.OrganizationMemberCreatedResponse;
import com.dannycodes.danipay.partners.dto.OrganizationMemberResponse;
import com.dannycodes.danipay.partners.dto.UpdateOrganizationMemberRoleRequest;
import com.dannycodes.danipay.partners.service.PartnerOrganizationMembersAppService;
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
@RequestMapping("/api/partners/org")
@RequiredArgsConstructor
@PreAuthorize("hasRole('AGENT')")
public class PartnerOrganizationMembersController {

	private final PartnerOrganizationMembersAppService partnerOrganizationMembersAppService;

	@PostMapping("/members")
	public OrganizationMemberCreatedResponse createMember(@RequestBody CreateOrganizationMemberRequest request, HttpServletRequest httpRequest) {
		return partnerOrganizationMembersAppService.createMember(request, httpRequest);
	}

	@PutMapping("/members/{memberId}/role")
	public OrganizationMemberResponse updateRole(@PathVariable Long memberId, @RequestBody UpdateOrganizationMemberRoleRequest request,
		HttpServletRequest httpRequest) {
		return partnerOrganizationMembersAppService.updateRole(memberId, request, httpRequest);
	}

	@PutMapping("/members/{memberId}/supervisor")
	public OrganizationMemberResponse updateSupervisor(@PathVariable Long memberId, @RequestBody AssignSupervisorRequest request,
		HttpServletRequest httpRequest) {
		return partnerOrganizationMembersAppService.updateSupervisor(memberId, request, httpRequest);
	}

	@GetMapping("/members")
	public List<OrganizationMemberResponse> listMembers() {
		return partnerOrganizationMembersAppService.listMembers();
	}
}
