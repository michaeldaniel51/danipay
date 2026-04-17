package com.dannycodes.danipay.compliance.controller;

import com.dannycodes.danipay.compliance.dto.LimitsResponse;
import com.dannycodes.danipay.compliance.service.LimitsAppService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/limits")
@RequiredArgsConstructor
public class LimitsController {

	private final LimitsAppService limitsAppService;

	@GetMapping("/me")
	public LimitsResponse me(HttpServletRequest httpRequest) {
		return limitsAppService.me(httpRequest);
	}
}
