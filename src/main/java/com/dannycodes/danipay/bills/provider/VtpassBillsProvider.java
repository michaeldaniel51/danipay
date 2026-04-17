package com.dannycodes.danipay.bills.provider;

import com.dannycodes.danipay.bills.provider.vtpass.VtpassClient;
import com.dannycodes.danipay.bills.provider.vtpass.VtpassPayRequest;
import com.dannycodes.danipay.bills.provider.vtpass.VtpassPayResponse;
import java.math.BigDecimal;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "danipay.bills.provider", havingValue = "vtpass")
public class VtpassBillsProvider implements BillsProvider {

	private final VtpassClient vtpassClient;

	@Override
	public VtuResult purchaseAirtime(String reference, String phoneNumber, String network, BigDecimal amount, String currency) {
		String serviceId = mapNetworkToServiceId(network, false);
		return pay(reference, serviceId, null, null, amount, phoneNumber);
	}

	@Override
	public VtuResult purchaseData(String reference, String phoneNumber, String network, String variationCode, BigDecimal amount,
		String currency) {
		String serviceId = mapNetworkToServiceId(network, true);
		return pay(reference, serviceId, null, variationCode, amount, phoneNumber);
	}

	@Override
	public VtuResult payElectricity(String reference, String phoneNumber, String disco, String meterNumber, String variationCode,
		BigDecimal amount, String currency) {
		if (disco == null || disco.isBlank()) {
			throw new IllegalArgumentException("disco is required");
		}
		return pay(reference, disco, meterNumber, variationCode, amount, phoneNumber);
	}

	@Override
	public VtuResult payTv(String reference, String phoneNumber, String service, String smartcardNumber, String variationCode,
		BigDecimal amount, String currency) {
		if (service == null || service.isBlank()) {
			throw new IllegalArgumentException("service is required");
		}
		return pay(reference, service, smartcardNumber, variationCode, amount, phoneNumber);
	}

	private VtuResult pay(String reference, String serviceId, String billersCode, String variationCode, BigDecimal amount,
		String phoneNumber) {
		VtpassPayResponse response = vtpassClient.pay(VtpassPayRequest.builder()
			.requestId(reference)
			.serviceId(serviceId)
			.billersCode(billersCode)
			.variationCode(variationCode)
			.amount(amount.toPlainString())
			.phone(phoneNumber)
			.build());

		if (response == null) {
			return VtuResult.builder().success(false).message("VTpass empty response").build();
		}

		boolean ok = "000".equals(response.getCode());
		String status = response.getContent() != null && response.getContent().getTransactions() != null
			? response.getContent().getTransactions().getStatus()
			: null;

		String providerRef = null;
		if (response.getContent() != null && response.getContent().getTransactions() != null) {
			providerRef = response.getContent().getTransactions().getTransactionId();
			if (providerRef == null || providerRef.isBlank()) {
				providerRef = response.getContent().getTransactions().getRequestId();
			}
		}

		if (!ok) {
			return VtuResult.builder()
				.success(false)
				.providerReference(providerRef)
				.message(response.getResponseDescription())
				.build();
		}

		boolean delivered = status == null || "delivered".equalsIgnoreCase(status) || "success".equalsIgnoreCase(status);
		if (!delivered) {
			return VtuResult.builder()
				.success(false)
				.providerReference(providerRef)
				.message("VTpass status: " + status)
				.build();
		}

		return VtuResult.builder()
			.success(true)
			.providerReference(providerRef)
			.message(response.getResponseDescription())
			.build();
	}

	private String mapNetworkToServiceId(String network, boolean data) {
		if (network == null || network.isBlank()) {
			throw new IllegalArgumentException("network is required");
		}
		String n = network.trim().toLowerCase(Locale.ROOT);
		if (!data) {
			return switch (n) {
				case "mtn" -> "mtn";
				case "glo" -> "glo";
				case "airtel" -> "airtel";
				case "9mobile", "etisalat" -> "etisalat";
				default -> throw new IllegalArgumentException("Unsupported network: " + network);
			};
		}

		return switch (n) {
			case "mtn" -> "mtn-data";
			case "glo" -> "glo-data";
			case "airtel" -> "airtel-data";
			case "9mobile", "etisalat" -> "etisalat-data";
			default -> throw new IllegalArgumentException("Unsupported network: " + network);
		};
	}
}

