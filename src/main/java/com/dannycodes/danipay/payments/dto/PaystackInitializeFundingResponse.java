package com.dannycodes.danipay.payments.dto;

import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class PaystackInitializeFundingResponse {
	String reference;
	String authorizationUrl;
	String accessCode;
	Instant expiresAt;
}

