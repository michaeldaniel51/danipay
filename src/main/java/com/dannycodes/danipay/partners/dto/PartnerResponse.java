package com.dannycodes.danipay.partners.dto;

import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class PartnerResponse {
	Long id;
	String name;
	String status;
	Instant createdAt;
}

