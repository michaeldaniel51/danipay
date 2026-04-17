package com.dannycodes.danipay.common.phone;

import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class PhoneNumberNormalizer {

	private final String defaultCountry;

	public PhoneNumberNormalizer(@Value("${danipay.phone.defaultCountry:NG}") String defaultCountry) {
		this.defaultCountry = defaultCountry == null ? "NG" : defaultCountry.trim().toUpperCase(Locale.ROOT);
	}

	/**
	 * Returns digits-only international number without "+" (e.g. 2348012345678).
	 * Supports common Nigerian inputs like 080..., +23480..., 23480..., 070..., etc.
	 */
	public String toIntlDigits(String raw) {
		if (raw == null || raw.isBlank()) {
			throw new IllegalArgumentException("phoneNumber is required");
		}

		String digits = raw.replaceAll("[^0-9+]", "").trim();
		if (digits.startsWith("+")) {
			digits = digits.substring(1);
		}
		digits = digits.replaceAll("\\D", "");

		if (digits.isBlank()) {
			throw new IllegalArgumentException("Invalid phoneNumber");
		}

		if ("NG".equals(defaultCountry)) {
			// local formats: 080xxxxxxxx, 070xxxxxxxx, 090xxxxxxxx, 081xxxxxxxx, 091xxxxxxxx
			if (digits.length() == 11 && digits.startsWith("0")) {
				digits = "234" + digits.substring(1);
			}
			// sometimes people pass 803... (10 digits) meaning 0803...
			if (digits.length() == 10 && (digits.startsWith("7") || digits.startsWith("8") || digits.startsWith("9"))) {
				digits = "234" + digits;
			}
			// ensure NG country code
			if (!digits.startsWith("234")) {
				throw new IllegalArgumentException("phoneNumber must be a Nigerian number (+234...)");
			}
		}

		// E.164 max 15 digits (without +). Min varies; pick a safe lower bound.
		if (digits.length() < 8 || digits.length() > 15) {
			throw new IllegalArgumentException("Invalid phoneNumber length");
		}

		return digits;
	}
}

