package com.dannycodes.danipay.verification.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(name = "VerifyOtpRequest", description = "OTP verification payload")
public class VerifyOtpRequest {
	@Schema(example = "EMAIL", description = "EMAIL or SMS")
	private String channel;

	@Schema(example = "123456")
	private String code;
}
