package com.dannycodes.danipay.kyc.dojah;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DojahPassportEntity {
	@JsonProperty("firstname")
	private String firstName;
	@JsonProperty("surname")
	private String lastName;
	@JsonProperty("birth_date")
	private String dateOfBirth; // format varies
}

