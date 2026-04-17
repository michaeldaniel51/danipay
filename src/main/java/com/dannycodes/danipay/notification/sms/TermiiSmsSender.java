package com.dannycodes.danipay.notification.sms;

import com.dannycodes.danipay.common.phone.PhoneNumberNormalizer;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
@ConditionalOnProperty(name = "danipay.sms.provider", havingValue = "termii")
public class TermiiSmsSender implements SmsSender {

	private final RestClient restClient;
	private final String apiKey;
	private final String senderId;
	private final String channel;
	private final PhoneNumberNormalizer phoneNumberNormalizer;

	public TermiiSmsSender(
		@Value("${danipay.termii.baseUrl:https://api.ng.termii.com}") String baseUrl,
		@Value("${danipay.termii.apiKey:}") String apiKey,
		@Value("${danipay.termii.senderId:Danipay}") String senderId,
		@Value("${danipay.termii.channel:dnd}") String channel,
		PhoneNumberNormalizer phoneNumberNormalizer
	) {
		if (apiKey == null || apiKey.isBlank()) {
			throw new IllegalArgumentException("Termii apiKey not configured (danipay.termii.apiKey)");
		}
		this.apiKey = apiKey;
		this.senderId = senderId;
		this.channel = channel;
		this.phoneNumberNormalizer = phoneNumberNormalizer;
		this.restClient = RestClient.builder()
			.baseUrl(baseUrl)
			.defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
			.build();
	}

	@Override
	public void send(String toPhone, String message) {
		String to = phoneNumberNormalizer.toIntlDigits(toPhone);
		Map<String, Object> payload = Map.of(
			"to", to,
			"from", senderId,
			"sms", message,
			"type", "plain",
			"channel", channel,
			"api_key", apiKey
		);

		restClient.post()
			.uri("/api/sms/send")
			.contentType(MediaType.APPLICATION_JSON)
			.body(payload)
			.retrieve()
			.toBodilessEntity();
	}
}
