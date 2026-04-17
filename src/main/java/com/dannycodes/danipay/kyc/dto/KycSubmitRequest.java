package com.dannycodes.danipay.kyc.dto;

import java.time.LocalDate;
import lombok.Data;

@Data
public class KycSubmitRequest {
	private String fullName;
	private LocalDate dateOfBirth;
	private String address;
	private String bvn;
	private String nin;
	private String passportNumber;
	private String passportImageUrl;
}
