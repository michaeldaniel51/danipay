package com.dannycodes.danipay.reports.dto;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class BillTypeSummaryResponse {
	String billType;
	long count;
	BigDecimal totalAmount;
}

