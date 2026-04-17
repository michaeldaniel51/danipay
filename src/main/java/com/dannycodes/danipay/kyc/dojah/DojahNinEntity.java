package com.dannycodes.danipay.kyc.dojah;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DojahNinEntity {
	@JsonProperty("firstname")
	private String firstName;
	@JsonProperty("surname")
	private String lastName;
	@JsonProperty("birthdate")
	private String dateOfBirth; // often yyyy-MM-dd
}

