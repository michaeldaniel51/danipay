package com.dannycodes.danipay.webhooks;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/webhooks/paystack")
@RequiredArgsConstructor
public class PaystackWebhookController {

	private final PaystackWebhookService paystackWebhookService;

	@PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
	public void handle(@RequestBody String rawBody, HttpServletRequest request) throws Exception {
		paystackWebhookService.handle(rawBody, request);
	}
}
