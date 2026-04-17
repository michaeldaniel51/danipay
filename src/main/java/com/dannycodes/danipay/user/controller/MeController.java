package com.dannycodes.danipay.user.controller;

import com.dannycodes.danipay.user.dto.MeResponse;
import com.dannycodes.danipay.user.dto.MyAuthoritiesResponse;
import com.dannycodes.danipay.user.service.MeAppService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/me")
@RequiredArgsConstructor
public class MeController {

	private final MeAppService meAppService;

	@GetMapping
	public MeResponse me(HttpServletRequest httpRequest) {
		return meAppService.me(httpRequest);
	}

	@GetMapping("/authorities")
	public MyAuthoritiesResponse authorities() {
		return meAppService.authorities();
	}
}
