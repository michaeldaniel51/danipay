package com.dannycodes.danipay.verification.controller;

import com.dannycodes.danipay.common.web.ApiError;
import com.dannycodes.danipay.verification.dto.ResendOtpRequest;
import com.dannycodes.danipay.verification.dto.VerifyOtpRequest;
import com.dannycodes.danipay.verification.service.VerificationAppService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication")
public class VerificationController {

	private final VerificationAppService verificationAppService;

	@PostMapping("/verify-otp")
	@Operation(summary = "Verify OTP", description = "Verifies OTP code for EMAIL or SMS.")
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "Verified",
			content = @Content(examples = @ExampleObject(value = "{\"success\":true}"))),
		@ApiResponse(responseCode = "409", description = "Invalid/expired OTP",
			content = @Content(schema = @Schema(implementation = ApiError.class)))
	})
	public Map<String, Object> verify(@RequestBody VerifyOtpRequest body, HttpServletRequest httpRequest) {
		return verificationAppService.verify(body, httpRequest);
	}

	@PostMapping("/resend-otp")
	@Operation(summary = "Resend OTP", description = "Sends a fresh OTP for EMAIL or SMS.")
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "OTP sent",
			content = @Content(examples = @ExampleObject(value = "{\"success\":true}"))),
		@ApiResponse(responseCode = "400", description = "Validation error",
			content = @Content(schema = @Schema(implementation = ApiError.class)))
	})
	public Map<String, Object> resend(@RequestBody ResendOtpRequest body, HttpServletRequest httpRequest) {
		return verificationAppService.resend(body, httpRequest);
	}
}
