package com.dannycodes.danipay.reports.dto;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class PerformerSummaryResponse {
	Long userId;
	BigDecimal totalAmount;
	BigDecimal totalCashCollected;
	long count;
}

