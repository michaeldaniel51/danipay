package com.dannycodes.danipay.auth.controller;

import com.dannycodes.danipay.auth.dto.AuthResponse;
import com.dannycodes.danipay.auth.dto.ChangePasswordRequest;
import com.dannycodes.danipay.auth.dto.LoginRequest;
import com.dannycodes.danipay.auth.dto.RefreshRequest;
import com.dannycodes.danipay.auth.dto.RegisterRequest;
import com.dannycodes.danipay.auth.service.AuthAppService;
import com.dannycodes.danipay.common.web.ApiError;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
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
public class AuthController {

	private final AuthAppService authAppService;

	@PostMapping("/register")
	@SecurityRequirements
	@Operation(summary = "Register user", description = "Creates a new user account and returns access/refresh tokens.")
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "Registered successfully",
			content = @Content(schema = @Schema(implementation = AuthResponse.class))),
		@ApiResponse(responseCode = "400", description = "Validation error",
			content = @Content(schema = @Schema(implementation = ApiError.class))),
		@ApiResponse(responseCode = "409", description = "Email or phone already registered",
			content = @Content(schema = @Schema(implementation = ApiError.class)))
	})
	public AuthResponse register(@RequestBody RegisterRequest request, HttpServletRequest httpRequest) {
		return authAppService.register(request, httpRequest);
	}

	@PostMapping("/login")
	@SecurityRequirements
	@Operation(summary = "Login", description = "Authenticates by email, phone number, or admin identifier.")
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "Logged in",
			content = @Content(schema = @Schema(implementation = AuthResponse.class))),
		@ApiResponse(responseCode = "401", description = "Invalid credentials or blocked user",
			content = @Content(schema = @Schema(implementation = ApiError.class)))
	})
	public AuthResponse login(@RequestBody LoginRequest request, HttpServletRequest httpRequest) {
		return authAppService.login(request, httpRequest);
	}

	@PostMapping("/refresh")
	@SecurityRequirements
	@Operation(summary = "Refresh access token", description = "Exchanges a valid refresh token for new session tokens.")
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "Refreshed",
			content = @Content(schema = @Schema(implementation = AuthResponse.class))),
		@ApiResponse(responseCode = "401", description = "Invalid refresh token",
			content = @Content(schema = @Schema(implementation = ApiError.class)))
	})
	public AuthResponse refresh(@RequestBody RefreshRequest request, HttpServletRequest httpRequest) {
		return authAppService.refresh(request, httpRequest);
	}

	@PostMapping("/logout")
	@Operation(summary = "Logout all sessions", description = "Revokes refresh tokens for the current user.")
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "Logged out",
			content = @Content(examples = @ExampleObject(value = "{\"success\":true}"))),
		@ApiResponse(responseCode = "401", description = "Unauthorized",
			content = @Content(schema = @Schema(implementation = ApiError.class)))
	})
	public Map<String, Object> logout(HttpServletRequest httpRequest) {
		return authAppService.logout(httpRequest);
	}

	@PostMapping("/change-password")
	@Operation(summary = "Change current password", description = "Allows authenticated users to change their password.")
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "Password updated"),
		@ApiResponse(responseCode = "400", description = "Validation error",
			content = @Content(schema = @Schema(implementation = ApiError.class))),
		@ApiResponse(responseCode = "401", description = "Unauthorized",
			content = @Content(schema = @Schema(implementation = ApiError.class)))
	})
	public Map<String, Object> changePassword(@RequestBody ChangePasswordRequest request, HttpServletRequest httpRequest) {
		return authAppService.changePassword(request, httpRequest);
	}
}
