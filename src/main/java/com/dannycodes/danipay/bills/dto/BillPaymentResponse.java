package com.dannycodes.danipay.bills.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
@Schema(name = "BillPaymentResponse", description = "Bill payment result")
public class BillPaymentResponse {
	@Schema(example = "21")
	Long id;

	@Schema(example = "AIR-202603301210")
	String reference;

	@Schema(example = "AIRTIME")
	String billType;

	@Schema(example = "MockBillsProvider")
	String provider;

	@Schema(example = "08012345678")
	String phoneNumber;

	@Schema(example = "MTN")
	String network;

	@Schema(example = "1000.00")
	BigDecimal amount;

	@Schema(example = "SUCCESS")
	String status;

	@Schema(example = "PVD-REF-90001")
	String providerReference;

	@Schema(example = "2026-03-30T12:17:00Z")
	Instant createdAt;
}
