package com.dannycodes.danipay.compliance.dto;

import java.time.Instant;
import java.time.LocalDate;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class ProfileResponse {
	Long userId;
	String tier;
	String firstName;
	String lastName;
	String middleName;
	LocalDate dateOfBirth;
	String addressLine1;
	String city;
	String state;
	String country;
	String postalCode;
	String sourceOfFunds;
	boolean pep;
	Instant createdAt;
	Instant updatedAt;
}

