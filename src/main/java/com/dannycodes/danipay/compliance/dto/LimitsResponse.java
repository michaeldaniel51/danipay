package com.dannycodes.danipay.compliance.dto;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class LimitsResponse {
	String tier;
	BigDecimal perTransactionLimit;
	BigDecimal dailyInflowLimit;
	BigDecimal dailyOutflowLimit;
	BigDecimal balanceLimit;
}

