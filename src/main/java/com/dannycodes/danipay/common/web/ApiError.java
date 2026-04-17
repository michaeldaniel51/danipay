package com.dannycodes.danipay.common.web;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
@Schema(name = "ApiError", description = "Standard API error response")
public class ApiError {
	@Schema(example = "2026-03-30T12:20:00Z")
	Instant timestamp;

	@Schema(example = "409")
	int status;

	@Schema(example = "Conflict")
	String error;

	@Schema(example = "Verify email and phone before performing this action")
	String message;

	@Schema(example = "/api/transfers")
	String path;
}
