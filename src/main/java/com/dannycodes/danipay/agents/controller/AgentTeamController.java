package com.dannycodes.danipay.agents.controller;

import com.dannycodes.danipay.agents.dto.MyMembershipResponse;
import com.dannycodes.danipay.agents.dto.TeamMemberResponse;
import com.dannycodes.danipay.agents.service.AgentTeamAppService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/agent/team")
@RequiredArgsConstructor
@PreAuthorize("hasRole('AGENT')")
public class AgentTeamController {

	private final AgentTeamAppService agentTeamAppService;

	@GetMapping("/me")
	public MyMembershipResponse me() {
		return agentTeamAppService.me();
	}

	@GetMapping("/me/subordinates")
	public List<TeamMemberResponse> mySubordinates() {
		return agentTeamAppService.mySubordinates();
	}
}
