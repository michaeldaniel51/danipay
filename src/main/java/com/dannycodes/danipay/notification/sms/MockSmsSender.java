package com.dannycodes.danipay.notification.sms;

import com.dannycodes.danipay.common.phone.PhoneNumberNormalizer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@ConditionalOnProperty(name = "danipay.sms.provider", havingValue = "mock", matchIfMissing = true)
public class MockSmsSender implements SmsSender {

	private final PhoneNumberNormalizer phoneNumberNormalizer;

	public MockSmsSender(PhoneNumberNormalizer phoneNumberNormalizer) {
		this.phoneNumberNormalizer = phoneNumberNormalizer;
	}

	@Override
	public void send(String toPhone, String message) {
		String to;
		try {
			to = phoneNumberNormalizer.toIntlDigits(toPhone);
		} catch (Exception e) {
			to = toPhone;
		}
		log.info("MOCK SMS to={} message={}", to, message);
	}
}
