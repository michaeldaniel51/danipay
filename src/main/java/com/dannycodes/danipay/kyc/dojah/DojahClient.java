package com.dannycodes.danipay.kyc.dojah;

import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class DojahClient {

	private final RestClient restClient;
	private final String appId;
	private final String secretKey;

	public DojahClient(
		@Value("${danipay.dojah.baseUrl:https://api.dojah.io}") String baseUrl,
		@Value("${danipay.dojah.appId:}") String appId,
		@Value("${danipay.dojah.secretKey:}") String secretKey
	) {
		this.appId = appId;
		this.secretKey = secretKey;

		this.restClient = RestClient.builder()
			.baseUrl(baseUrl)
			.defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
			.build();
	}

	public DojahLookupResponse<DojahBvnEntity> lookupBvn(String bvn) {
		requireConfigured();
		return restClient.get()
			.uri("/api/v1/kyc/bvn?bvn={bvn}", Map.of("bvn", bvn))
			.header("AppId", appId)
			.header(HttpHeaders.AUTHORIZATION, secretKey)
			.retrieve()
			.body(DojahLookupResponse.class);
	}

	public DojahLookupResponse<DojahNinEntity> lookupNin(String nin) {
		requireConfigured();
		return restClient.get()
			.uri("/api/v1/kyc/nin?nin={nin}", Map.of("nin", nin))
			.header("AppId", appId)
			.header(HttpHeaders.AUTHORIZATION, secretKey)
			.retrieve()
			.body(DojahLookupResponse.class);
	}

	public DojahLookupResponse<DojahPassportEntity> lookupPassport(String passportNumber, String surname) {
		requireConfigured();
		return restClient.get()
			.uri("/api/v1/kyc/passport?passport_number={passport_number}&surname={surname}", Map.of(
				"passport_number", passportNumber,
				"surname", surname
			))
			.header("AppId", appId)
			.header(HttpHeaders.AUTHORIZATION, secretKey)
			.retrieve()
			.body(DojahLookupResponse.class);
	}

	private void requireConfigured() {
		if (appId == null || appId.isBlank() || secretKey == null || secretKey.isBlank()) {
			throw new IllegalStateException("Dojah not configured (danipay.dojah.appId, danipay.dojah.secretKey)");
		}
	}
}
