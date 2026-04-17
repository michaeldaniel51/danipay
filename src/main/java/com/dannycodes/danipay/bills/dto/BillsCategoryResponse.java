package com.dannycodes.danipay.bills.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class BillsCategoryResponse {
	String identifier;
	String name;
}

