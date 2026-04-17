package com.dannycodes.danipay.common.money;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class MoneyRules {

	private MoneyRules() {
	}

	public static BigDecimal normalize(BigDecimal amount) {
		if (amount == null) {
			return null;
		}
		return amount.setScale(2, RoundingMode.UNNECESSARY);
	}

	public static void requirePositive(BigDecimal amount, String fieldName) {
		if (amount == null) {
			throw new IllegalArgumentException(fieldName + " is required");
		}
		if (amount.signum() <= 0) {
			throw new IllegalArgumentException(fieldName + " must be > 0");
		}
		if (amount.scale() > 2) {
			throw new IllegalArgumentException(fieldName + " must have at most 2 decimal places");
		}
	}
}
