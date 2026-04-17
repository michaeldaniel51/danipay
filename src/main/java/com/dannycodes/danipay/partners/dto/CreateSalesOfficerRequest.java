package com.dannycodes.danipay.partners.dto;

import lombok.Data;

@Data
public class CreateSalesOfficerRequest {
	private String email;
	private String phoneNumber;
	private String password;
	private String firstName;
	private String lastName;
	private String middleName;
	private Long teamLeadMemberId;
}
