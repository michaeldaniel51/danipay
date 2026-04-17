package com.dannycodes.danipay.approvals.dto;

import lombok.Data;

@Data
public class TierUpgradeApprovalRequest {
	private Long userId;
	private String targetTier; // TIER_1, TIER_2, ...
	private String note;
}

