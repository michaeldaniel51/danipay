package com.dannycodes.danipay.bills.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import lombok.Data;

@Data
@Schema(name = "AirtimePurchaseRequest", description = "Airtime purchase payload")
public class AirtimePurchaseRequest {
	@Schema(example = "AIR-202603301210")
	private String reference;

	@Schema(example = "1", description = "Optional for self-service")
	private Long walletId;

	@Schema(example = "08012345678")
	private String phoneNumber;

	@Schema(example = "MTN")
	private String network;

	@Schema(example = "1000.00")
	private BigDecimal amount;
}
