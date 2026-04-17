package com.dannycodes.danipay.bills.provider;

import java.math.BigDecimal;

public interface BillsProvider {
	VtuResult purchaseAirtime(String reference, String phoneNumber, String network, BigDecimal amount, String currency);

	VtuResult purchaseData(String reference, String phoneNumber, String network, String variationCode, BigDecimal amount,
		String currency);

	VtuResult payElectricity(String reference, String phoneNumber, String disco, String meterNumber, String variationCode,
		BigDecimal amount, String currency);

	VtuResult payTv(String reference, String phoneNumber, String service, String smartcardNumber, String variationCode,
		BigDecimal amount, String currency);
}

