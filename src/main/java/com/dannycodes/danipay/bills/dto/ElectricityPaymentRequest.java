package com.dannycodes.danipay.bills.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import lombok.Data;

@Data
@Schema(name = "ElectricityPaymentRequest", description = "Electricity bill payment payload")
public class ElectricityPaymentRequest {
	@Schema(example = "ELEC-202603301214")
	private String reference;

	@Schema(example = "1", description = "Optional for self-service")
	private Long walletId;

	@Schema(example = "08012345678")
	private String phoneNumber;

	@Schema(example = "ikeja-electric")
	private String disco;

	@Schema(example = "12345678901")
	private String meterNumber;

	@Schema(example = "PREPAID", description = "PREPAID or POSTPAID")
	private String meterType;

	@Schema(example = "5000.00")
	private BigDecimal amount;
}
