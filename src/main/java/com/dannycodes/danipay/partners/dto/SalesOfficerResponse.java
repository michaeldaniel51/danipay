package com.dannycodes.danipay.partners.dto;

import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class SalesOfficerResponse {
	Long memberId;
	Long userId;
	Long organizationId;
	Long agentWalletId;
	Long supervisorMemberId;
	String email;
	String phoneNumber;
	String role;
	String memberRole;
	String status;
	Instant createdAt;
}
