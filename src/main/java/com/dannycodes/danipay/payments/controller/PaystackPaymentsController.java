package com.dannycodes.danipay.payments.controller;

import com.dannycodes.danipay.payments.dto.PaystackInitializeFundingRequest;
import com.dannycodes.danipay.payments.dto.PaystackInitializeFundingResponse;
import com.dannycodes.danipay.payments.service.PaystackPaymentsAppService;
import com.dannycodes.danipay.transaction.dto.TransactionResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments/paystack")
@RequiredArgsConstructor
public class PaystackPaymentsController {

	private final PaystackPaymentsAppService paystackPaymentsAppService;

	@PostMapping("/initialize")
	public PaystackInitializeFundingResponse initialize(@RequestBody PaystackInitializeFundingRequest request, HttpServletRequest httpRequest) {
		return paystackPaymentsAppService.initialize(request, httpRequest);
	}

	@GetMapping("/verify/{reference}")
	public TransactionResponse verify(@PathVariable String reference, HttpServletRequest httpRequest) {
		return paystackPaymentsAppService.verify(reference, httpRequest);
	}
}
