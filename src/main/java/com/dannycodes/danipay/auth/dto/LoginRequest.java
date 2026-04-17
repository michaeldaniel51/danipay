package com.dannycodes.danipay.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(name = "LoginRequest", description = "Login with email, phone number, or admin identifier")
public class LoginRequest {
	@Schema(example = "admin")
	private String identifier;

	@Schema(example = "password")
	private String password;

	@Schema(example = "SMS", description = "Preferred OTP channel when verification is pending: EMAIL or SMS")
	private String otpChannel;
}
