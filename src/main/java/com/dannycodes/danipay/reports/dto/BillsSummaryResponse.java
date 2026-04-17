package com.dannycodes.danipay.reports.dto;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class BillsSummaryResponse {
	long totalCount;
	long successCount;
	long failedCount;
	BigDecimal totalAmount;
	BigDecimal totalCashCollected;
}

