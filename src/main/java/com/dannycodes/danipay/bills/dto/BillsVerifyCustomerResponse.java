package com.dannycodes.danipay.bills.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class BillsVerifyCustomerResponse {
	boolean success;
	String message;
	String customerName;
	String customerAddress;
	String customerId;
}

