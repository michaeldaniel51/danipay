package com.dannycodes.danipay.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(name = "RegisterRequest", description = "User registration payload")
public class RegisterRequest {
	@Schema(example = "John")
	private String firstName;

	@Schema(example = "Doe")
	private String lastName;

	@Schema(example = "Michael", description = "Optional middle name")
	private String middleName;

	@Schema(example = "john.doe@example.com")
	private String email;

	@Schema(example = "+2348012345678")
	private String phoneNumber;

	@Schema(example = "Password123!")
	private String password;

	@Schema(example = "EMAIL", description = "Preferred OTP channel: EMAIL or SMS")
	private String otpChannel;
}
