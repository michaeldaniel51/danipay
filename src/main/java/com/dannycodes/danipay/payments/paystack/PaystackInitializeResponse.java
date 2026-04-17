package com.dannycodes.danipay.payments.paystack;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class PaystackInitializeResponse {
	private boolean status;
	private String message;
	private DataPayload data;

	@Data
	public static class DataPayload {
		@JsonProperty("authorization_url")
		private String authorizationUrl;
		@JsonProperty("access_code")
		private String accessCode;
		private String reference;
	}
}

