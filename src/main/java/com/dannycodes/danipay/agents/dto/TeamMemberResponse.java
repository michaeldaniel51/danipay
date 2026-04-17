package com.dannycodes.danipay.agents.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class TeamMemberResponse {
	Long memberId;
	Long userId;
	String email;
	String phoneNumber;
	String memberRole;
	String memberStatus;
}

