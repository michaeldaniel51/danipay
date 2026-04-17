package com.dannycodes.danipay.verification.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(name = "ResendOtpRequest", description = "OTP resend payload")
public class ResendOtpRequest {
	@Schema(example = "SMS", description = "EMAIL or SMS")
	private String channel;
}
