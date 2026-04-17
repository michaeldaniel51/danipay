package com.dannycodes.danipay.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(name = "RefreshRequest", description = "Refresh token payload")
public class RefreshRequest {
	@Schema(example = "rft_9cb63b7ec0b3429c98e2b7c6d6b85f95")
	private String refreshToken;
}
