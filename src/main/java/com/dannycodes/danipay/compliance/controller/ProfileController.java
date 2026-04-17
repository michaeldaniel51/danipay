package com.dannycodes.danipay.compliance.controller;

import com.dannycodes.danipay.compliance.dto.ProfileResponse;
import com.dannycodes.danipay.compliance.dto.UpdateProfileRequest;
import com.dannycodes.danipay.compliance.service.ProfileAppService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

	private final ProfileAppService profileAppService;

	@GetMapping("/me")
	public ProfileResponse me(HttpServletRequest httpRequest) {
		return profileAppService.me(httpRequest);
	}

	@PutMapping("/me")
	public ProfileResponse update(@RequestBody UpdateProfileRequest body, HttpServletRequest httpRequest) {
		return profileAppService.update(body, httpRequest);
	}
}
