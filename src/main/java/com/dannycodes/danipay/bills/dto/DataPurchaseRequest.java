package com.dannycodes.danipay.bills.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import lombok.Data;

@Data
@Schema(name = "DataPurchaseRequest", description = "Data bundle purchase payload")
public class DataPurchaseRequest {
	@Schema(example = "DATA-202603301212")
	private String reference;

	@Schema(example = "1", description = "Optional for self-service")
	private Long walletId;

	@Schema(example = "08012345678")
	private String phoneNumber;

	@Schema(example = "MTN")
	private String network;

	@Schema(example = "mtn-10gb")
	private String variationCode;

	@Schema(example = "3500.00")
	private BigDecimal amount;
}
