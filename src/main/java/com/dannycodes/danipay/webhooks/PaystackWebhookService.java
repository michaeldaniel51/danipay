package com.dannycodes.danipay.webhooks;

import com.dannycodes.danipay.audit.service.AuditService;
import com.dannycodes.danipay.common.web.UnauthorizedException;
import com.dannycodes.danipay.payments.service.PaystackFundingService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PaystackWebhookService {

	private final PaystackFundingService paystackFundingService;
	private final ObjectMapper objectMapper;
	private final AuditService auditService;

	@Value("${danipay.paystack.secretKey:}")
	private String paystackSecretKey;

	public void handle(String rawBody, HttpServletRequest request) throws Exception {
		verifySignature(rawBody, request.getHeader("x-paystack-signature"));

		JsonNode root = objectMapper.readTree(rawBody);
		String event = root.path("event").asText("");
		if (!"charge.success".equalsIgnoreCase(event)) {
			return;
		}

		String reference = root.path("data").path("reference").asText(null);
		if (reference == null || reference.isBlank()) {
			return;
		}

		paystackFundingService.verifyAndCreditFromWebhook(reference);
		auditService.log(null, "PAYSTACK_WEBHOOK_CHARGE_SUCCESS", "FundingAttempt", reference, request, Map.of());
	}

	private void verifySignature(String body, String signature) throws Exception {
		if (paystackSecretKey == null || paystackSecretKey.isBlank()) {
			throw new UnauthorizedException("Paystack secret key not configured");
		}
		if (signature == null || signature.isBlank()) {
			throw new UnauthorizedException("Missing x-paystack-signature");
		}

		Mac mac = Mac.getInstance("HmacSHA512");
		mac.init(new SecretKeySpec(paystackSecretKey.getBytes(StandardCharsets.UTF_8), "HmacSHA512"));
		byte[] digest = mac.doFinal(body.getBytes(StandardCharsets.UTF_8));
		String expected = bytesToHex(digest);
		if (!constantTimeEquals(expected, signature.trim())) {
			throw new UnauthorizedException("Invalid webhook signature");
		}
	}

	private boolean constantTimeEquals(String a, String b) {
		if (a == null || b == null) {
			return false;
		}
		if (a.length() != b.length()) {
			return false;
		}
		int result = 0;
		for (int i = 0; i < a.length(); i++) {
			result |= a.charAt(i) ^ b.charAt(i);
		}
		return result == 0;
	}

	private String bytesToHex(byte[] bytes) {
		char[] hexArray = "0123456789abcdef".toCharArray();
		char[] hexChars = new char[bytes.length * 2];
		for (int j = 0; j < bytes.length; j++) {
			int v = bytes[j] & 0xFF;
			hexChars[j * 2] = hexArray[v >>> 4];
			hexChars[j * 2 + 1] = hexArray[v & 0x0F];
		}
		return new String(hexChars);
	}
}

