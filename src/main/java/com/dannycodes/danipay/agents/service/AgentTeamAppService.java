package com.dannycodes.danipay.agents.service;

import com.dannycodes.danipay.agents.dto.MyMembershipResponse;
import com.dannycodes.danipay.agents.dto.TeamMemberResponse;
import com.dannycodes.danipay.security.CurrentUser;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AgentTeamAppService {

	private final AgentTeamService agentTeamService;

	public MyMembershipResponse me() {
		return agentTeamService.myMembership(CurrentUser.id());
	}

	public List<TeamMemberResponse> mySubordinates() {
		return agentTeamService.mySubordinates(CurrentUser.id());
	}
}

