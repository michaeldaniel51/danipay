package com.dannycodes.danipay.approvals.dto;

import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ApprovalResponse {
	Long id;
	String type;
	String status;
	Long makerUserId;
	Long checkerUserId;
	String payloadJson;
	String decisionNote;
	String executionResultJson;
	String failureReason;
	Instant createdAt;
	Instant decidedAt;
	Instant executedAt;
}

