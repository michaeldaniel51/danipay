package com.dannycodes.danipay.partners.controller;

import com.dannycodes.danipay.partners.dto.AssignSupervisorRequest;
import com.dannycodes.danipay.partners.dto.CreatePartnerRequest;
import com.dannycodes.danipay.partners.dto.CreateSalesOfficerRequest;
import com.dannycodes.danipay.partners.dto.CreateTeamLeadRequest;
import com.dannycodes.danipay.partners.dto.OrganizationMemberResponse;
import com.dannycodes.danipay.partners.dto.PartnerResponse;
import com.dannycodes.danipay.partners.dto.SalesOfficerResponse;
import com.dannycodes.danipay.partners.dto.TeamLeadResponse;
import com.dannycodes.danipay.partners.service.AdminPartnersAppService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/partners")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('PERM_PARTNER_MANAGE')")
public class AdminPartnersController {

	private final AdminPartnersAppService adminPartnersAppService;

	@PostMapping
	public PartnerResponse create(@RequestBody CreatePartnerRequest request, HttpServletRequest httpRequest) {
		return adminPartnersAppService.create(request, httpRequest);
	}

	@PostMapping("/{organizationId}/sales-officers")
	public SalesOfficerResponse createSalesOfficer(@PathVariable Long organizationId, @RequestBody CreateSalesOfficerRequest request,
		HttpServletRequest httpRequest) {
		return adminPartnersAppService.createSalesOfficer(organizationId, request, httpRequest);
	}

	@PostMapping("/{organizationId}/team-leads")
	public TeamLeadResponse createTeamLead(@PathVariable Long organizationId, @RequestBody CreateTeamLeadRequest request,
		HttpServletRequest httpRequest) {
		return adminPartnersAppService.createTeamLead(organizationId, request, httpRequest);
	}

	@PutMapping("/{organizationId}/sales-officers/{salesOfficerMemberId}/supervisor")
	public SalesOfficerResponse assignSupervisor(@PathVariable Long organizationId, @PathVariable Long salesOfficerMemberId,
		@RequestBody AssignSupervisorRequest request, HttpServletRequest httpRequest) {
		return adminPartnersAppService.assignSupervisor(organizationId, salesOfficerMemberId, request, httpRequest);
	}

	@GetMapping("/{organizationId}/members")
	public List<OrganizationMemberResponse> listMembers(@PathVariable Long organizationId) {
		return adminPartnersAppService.listMembers(organizationId);
	}

	@GetMapping("/{organizationId}/team-leads/{teamLeadMemberId}/sales-officers")
	public List<OrganizationMemberResponse> listSalesOfficersUnder(@PathVariable Long organizationId, @PathVariable Long teamLeadMemberId) {
		return adminPartnersAppService.listSalesOfficersUnder(organizationId, teamLeadMemberId);
	}
}
