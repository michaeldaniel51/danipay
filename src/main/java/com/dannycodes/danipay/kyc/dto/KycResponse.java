package com.dannycodes.danipay.kyc.dto;

import java.time.Instant;
import java.time.LocalDate;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class KycResponse {
	Long id;
	Long userId;
	String status;
	String method;
	String fullName;
	LocalDate dateOfBirth;
	String address;
	String bvnLast4;
	String ninLast4;
	String passportLast4;
	String passportImageUrl;
	int verificationAttempts;
	Instant nextVerificationAt;
	Instant createdAt;
}
