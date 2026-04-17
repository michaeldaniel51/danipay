package com.dannycodes.danipay.notification.email;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@ConditionalOnProperty(name = "danipay.email.provider", havingValue = "mock", matchIfMissing = true)
public class MockEmailSender implements EmailSender {
	@Override
	public void send(String toEmail, String subject, String body) {
		log.info("MOCK EMAIL to={} subject={} body={}", toEmail, subject, body);
	}
}

