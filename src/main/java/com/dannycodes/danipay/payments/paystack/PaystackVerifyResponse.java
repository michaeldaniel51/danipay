package com.dannycodes.danipay.payments.paystack;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class PaystackVerifyResponse {
	private boolean status;
	private String message;
	private DataPayload data;

	@Data
	public static class DataPayload {
		private String status;
		private long amount;
		private String currency;
		private String reference;
		private String id;
		@JsonProperty("gateway_response")
		private String gatewayResponse;
	}
}

