package com.dannycodes.danipay.notification.email;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
@ConditionalOnProperty(name = "danipay.email.provider", havingValue = "sendgrid")
public class SendGridEmailSender implements EmailSender {

	private final RestClient restClient;
	private final String apiKey;
	private final String fromEmail;
	private final String fromName;

	public SendGridEmailSender(
		@Value("${danipay.sendgrid.baseUrl:https://api.sendgrid.com}") String baseUrl,
		@Value("${danipay.sendgrid.apiKey:}") String apiKey,
		@Value("${danipay.sendgrid.fromEmail:}") String fromEmail,
		@Value("${danipay.sendgrid.fromName:Danipay}") String fromName
	) {
		if (apiKey == null || apiKey.isBlank()) {
			throw new IllegalArgumentException("SendGrid apiKey not configured (danipay.sendgrid.apiKey)");
		}
		if (fromEmail == null || fromEmail.isBlank()) {
			throw new IllegalArgumentException("SendGrid fromEmail not configured (danipay.sendgrid.fromEmail)");
		}
		this.apiKey = apiKey;
		this.fromEmail = fromEmail;
		this.fromName = fromName;
		this.restClient = RestClient.builder()
			.baseUrl(baseUrl)
			.defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
			.defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
			.build();
	}

	@Override
	public void send(String toEmail, String subject, String body) {
		Map<String, Object> payload = Map.of(
			"personalizations", List.of(Map.of("to", List.of(Map.of("email", toEmail)))),
			"from", Map.of("email", fromEmail, "name", fromName),
			"subject", subject,
			"content", List.of(Map.of("type", "text/plain", "value", body))
		);

		restClient.post()
			.uri("/v3/mail/send")
			.contentType(MediaType.APPLICATION_JSON)
			.body(payload)
			.retrieve()
			.toBodilessEntity();
	}
}

