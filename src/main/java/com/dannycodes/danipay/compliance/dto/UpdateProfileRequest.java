package com.dannycodes.danipay.compliance.dto;

import java.time.LocalDate;
import lombok.Data;

@Data
public class UpdateProfileRequest {
	private String firstName;
	private String lastName;
	private String middleName;
	private LocalDate dateOfBirth;
	private String addressLine1;
	private String city;
	private String state;
	private String country;
	private String postalCode;
	private String sourceOfFunds; // enum name
	private Boolean pep;
}

