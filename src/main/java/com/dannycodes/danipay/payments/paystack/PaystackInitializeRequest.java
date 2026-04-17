package com.dannycodes.danipay.payments.paystack;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class PaystackInitializeRequest {
	String email;
	long amount;
	String reference;

	@JsonProperty("callback_url")
	String callbackUrl;
}

