package com.dannycodes.danipay.kyc.dto;

import java.time.Instant;
import java.time.LocalDate;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class AdminKycResponse {
	Long id;
	Long userId;
	String userEmail;
	String userPhoneNumber;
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
	Instant lastVerificationAt;
	String lastVerificationError;
	Instant createdAt;
	Instant updatedAt;
	Long createdBy;
	Long updatedBy;
}

