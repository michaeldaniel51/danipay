package com.dannycodes.danipay.bills.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class BillsServiceResponse {
	String serviceId;
	String name;
	String identifier;
}

