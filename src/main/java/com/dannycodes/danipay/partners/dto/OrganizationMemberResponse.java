package com.dannycodes.danipay.partners.dto;

import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class OrganizationMemberResponse {
	Long memberId;
	Long userId;
	Long organizationId;
	String memberRole;
	String memberStatus;
	Long supervisorMemberId;
	String email;
	String phoneNumber;
	String userRole;
	String userStatus;
	Instant createdAt;
}

