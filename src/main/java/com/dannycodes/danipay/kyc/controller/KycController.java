package com.dannycodes.danipay.kyc.controller;

import com.dannycodes.danipay.kyc.dto.KycResponse;
import com.dannycodes.danipay.kyc.dto.KycSubmitRequest;
import com.dannycodes.danipay.kyc.service.KycAppService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/kyc")
@RequiredArgsConstructor
public class KycController {

	private final KycAppService kycAppService;

	@PostMapping("/submit")
	public KycResponse submit(@RequestBody KycSubmitRequest body, HttpServletRequest httpRequest) {
		return kycAppService.submit(body, httpRequest);
	}

	@GetMapping("/me")
	public KycResponse me(HttpServletRequest httpRequest) {
		return kycAppService.me(httpRequest);
	}
}
