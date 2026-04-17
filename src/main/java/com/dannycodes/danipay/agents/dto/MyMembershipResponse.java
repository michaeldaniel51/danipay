package com.dannycodes.danipay.agents.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class MyMembershipResponse {
	Long organizationId;
	String organizationName;
	Long memberId;
	String memberRole;
	String memberStatus;
	Long supervisorMemberId;
	String supervisorEmail;
	String supervisorPhoneNumber;
}

