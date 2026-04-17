package com.dannycodes.danipay.bills.dto;

import lombok.Data;

@Data
public class BillsVerifyCustomerRequest {
	private String serviceId;
	private String customerId; // meter number / smartcard number
	private String type; // prepaid/postpaid when applicable
}

