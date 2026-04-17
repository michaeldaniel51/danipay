package com.dannycodes.danipay.reports.dto;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class OrgMemberBillsSummaryResponse {
	Long memberId;
	Long userId;
	String email;
	String phoneNumber;
	String memberRole;
	long totalCount;
	long successCount;
	long failedCount;
	BigDecimal totalAmount;
	BigDecimal totalCashCollected;
}

