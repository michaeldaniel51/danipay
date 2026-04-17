package com.dannycodes.danipay.partners.dto;

import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class OrganizationMemberCreatedResponse {
	Long memberId;
	Long userId;
	Long organizationId;
	Long agentWalletId;
	String email;
	String phoneNumber;
	String userRole;
	String memberRole;
	String userStatus;
	String memberStatus;
	Instant createdAt;
}

