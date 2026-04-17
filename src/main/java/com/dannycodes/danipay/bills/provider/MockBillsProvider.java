package com.dannycodes.danipay.bills.provider;

import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "danipay.bills.provider", havingValue = "mock", matchIfMissing = true)
public class MockBillsProvider implements BillsProvider {

	@Override
	public VtuResult purchaseAirtime(String reference, String phoneNumber, String network, BigDecimal amount, String currency) {
		return okOrFail(phoneNumber, "VTU-" + UUID.randomUUID());
	}

	@Override
	public VtuResult purchaseData(String reference, String phoneNumber, String network, String variationCode, BigDecimal amount,
		String currency) {
		return okOrFail(phoneNumber, "DATA-" + UUID.randomUUID());
	}

	@Override
	public VtuResult payElectricity(String reference, String phoneNumber, String disco, String meterNumber, String variationCode,
		BigDecimal amount, String currency) {
		return okOrFail(phoneNumber, "ELEC-" + UUID.randomUUID());
	}

	@Override
	public VtuResult payTv(String reference, String phoneNumber, String service, String smartcardNumber, String variationCode,
		BigDecimal amount, String currency) {
		return okOrFail(phoneNumber, "TV-" + UUID.randomUUID());
	}

	private VtuResult okOrFail(String phoneNumber, String providerReference) {
		if (phoneNumber != null && phoneNumber.startsWith("000")) {
			return VtuResult.builder()
				.success(false)
				.message("Mock provider failure")
				.build();
		}
		return VtuResult.builder()
			.success(true)
			.providerReference(providerReference)
			.message("Mock success")
			.build();
	}
}

