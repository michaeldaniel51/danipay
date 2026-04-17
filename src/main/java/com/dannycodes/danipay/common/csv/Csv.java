package com.dannycodes.danipay.common.csv;

import java.math.BigDecimal;
import java.time.Instant;

public final class Csv {
	private Csv() {
	}

	public static String q(String s) {
		if (s == null) {
			return "";
		}
		return "\"" + s.replace("\"", "\"\"") + "\"";
	}

	public static String v(Long v) {
		return v == null ? "" : String.valueOf(v);
	}

	public static String v(Boolean v) {
		return v == null ? "" : String.valueOf(v);
	}

	public static String v(BigDecimal v) {
		return v == null ? "" : v.toPlainString();
	}

	public static String v(Instant v) {
		return q(v == null ? null : v.toString());
	}
}

