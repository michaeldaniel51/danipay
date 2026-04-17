package com.dannycodes.danipay.payments.paystack;

import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class PaystackClient {

	private final RestClient restClient;
	private final String secretKey;

	public PaystackClient(@Value("${danipay.paystack.baseUrl:https://api.paystack.co}") String baseUrl,
		@Value("${danipay.paystack.secretKey:}") String secretKey) {
		this.secretKey = secretKey;
		this.restClient = RestClient.builder()
			.baseUrl(baseUrl)
			.defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
			.build();
	}

	public PaystackInitializeResponse initialize(PaystackInitializeRequest request) {
		requireConfigured();
		return restClient.post()
			.uri("/transaction/initialize")
			.contentType(MediaType.APPLICATION_JSON)
			.header(HttpHeaders.AUTHORIZATION, "Bearer " + secretKey)
			.body(request)
			.retrieve()
			.body(PaystackInitializeResponse.class);
	}

	public PaystackVerifyResponse verify(String reference) {
		requireConfigured();
		return restClient.get()
			.uri("/transaction/verify/{reference}", Map.of("reference", reference))
			.header(HttpHeaders.AUTHORIZATION, "Bearer " + secretKey)
			.retrieve()
			.body(PaystackVerifyResponse.class);
	}

	private void requireConfigured() {
		if (secretKey == null || secretKey.isBlank()) {
			throw new IllegalStateException("Paystack secret key not configured (danipay.paystack.secretKey)");
		}
	}
}
