package com.dannycodes.danipay.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
@Schema(name = "AuthResponse", description = "Authentication response with access and refresh tokens")
public class AuthResponse {
	@Schema(example = "1")
	Long userId;

	@Schema(example = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxIiwiaWF0IjoxNzA5MjAwMDAwLCJleHAiOjE3MDkyMDA5MDB9.example-signature")
	String token;

	@Schema(example = "2026-03-30T12:30:00Z")
	Instant expiresAt;

	@Schema(example = "1")
	Long walletId;

	@Schema(example = "rft_9cb63b7ec0b3429c98e2b7c6d6b85f95")
	String refreshToken;

	@Schema(example = "2026-04-29T12:15:00Z")
	Instant refreshExpiresAt;

	@Schema(example = "OTP has been sent to your email")
	String message;
}
