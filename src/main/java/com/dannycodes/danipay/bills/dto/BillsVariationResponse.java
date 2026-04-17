package com.dannycodes.danipay.bills.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class BillsVariationResponse {
	String name;
	String variationCode;
	String amount;
}

