package com.dannycodes.danipay.bills.provider.vtpass;

import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@ConditionalOnProperty(name = "danipay.bills.provider", havingValue = "vtpass")
public class VtpassClient {

	private final RestClient restClient;
	private final String apiKey;
	private final String publicKey;
	private final String secretKey;

	public VtpassClient(
		@Value("${danipay.vtpass.baseUrl:https://sandbox.vtpass.com}") String baseUrl,
		@Value("${danipay.vtpass.apiKey:}") String apiKey,
		@Value("${danipay.vtpass.publicKey:}") String publicKey,
		@Value("${danipay.vtpass.secretKey:}") String secretKey
	) {
		if (apiKey == null || apiKey.isBlank()) {
			throw new IllegalArgumentException("VTpass apiKey not configured (danipay.vtpass.apiKey)");
		}
		if (publicKey == null || publicKey.isBlank()) {
			throw new IllegalArgumentException("VTpass publicKey not configured (danipay.vtpass.publicKey)");
		}
		if (secretKey == null || secretKey.isBlank()) {
			throw new IllegalArgumentException("VTpass secretKey not configured (danipay.vtpass.secretKey)");
		}
		this.apiKey = apiKey;
		this.publicKey = publicKey;
		this.secretKey = secretKey;

		this.restClient = RestClient.builder()
			.baseUrl(baseUrl)
			.defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
			.build();
	}

	public VtpassPayResponse pay(VtpassPayRequest request) {
		return restClient.post()
			.uri("/api/pay")
			.contentType(MediaType.APPLICATION_JSON)
			.header("api-key", apiKey)
			.header("secret-key", secretKey)
			.body(request)
			.retrieve()
			.body(VtpassPayResponse.class);
	}

	public VtpassRequeryResponse requery(String requestId) {
		return restClient.post()
			.uri("/api/requery")
			.contentType(MediaType.APPLICATION_JSON)
			.header("api-key", apiKey)
			.header("secret-key", secretKey)
			.body(Map.of("request_id", requestId))
			.retrieve()
			.body(VtpassRequeryResponse.class);
	}

	public VtpassServiceCategoriesResponse categories() {
		return restClient.get()
			.uri("/api/service-categories")
			.header("api-key", apiKey)
			.header("public-key", publicKey)
			.retrieve()
			.body(VtpassServiceCategoriesResponse.class);
	}

	public VtpassServicesResponse services(String identifier) {
		return restClient.get()
			.uri("/api/services?identifier={identifier}", Map.of("identifier", identifier))
			.header("api-key", apiKey)
			.header("public-key", publicKey)
			.retrieve()
			.body(VtpassServicesResponse.class);
	}

	public VtpassServiceVariationsResponse variations(String serviceId) {
		return restClient.get()
			.uri("/api/service-variations?serviceID={serviceID}", Map.of("serviceID", serviceId))
			.header("api-key", apiKey)
			.header("public-key", publicKey)
			.retrieve()
			.body(VtpassServiceVariationsResponse.class);
	}

	public VtpassMerchantVerifyResponse merchantVerify(String serviceId, String billersCode, String type) {
		return restClient.post()
			.uri("/api/merchant-verify")
			.contentType(MediaType.APPLICATION_JSON)
			.header("api-key", apiKey)
			.header("secret-key", secretKey)
			.body(VtpassMerchantVerifyRequest.builder()
				.serviceId(serviceId)
				.billersCode(billersCode)
				.type(type)
				.build())
			.retrieve()
			.body(VtpassMerchantVerifyResponse.class);
	}
}
