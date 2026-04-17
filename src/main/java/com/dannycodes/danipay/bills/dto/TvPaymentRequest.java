package com.dannycodes.danipay.bills.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import lombok.Data;

@Data
@Schema(name = "TvPaymentRequest", description = "TV subscription payment payload")
public class TvPaymentRequest {
	@Schema(example = "TV-202603301216")
	private String reference;

	@Schema(example = "1", description = "Optional for self-service")
	private Long walletId;

	@Schema(example = "08012345678")
	private String phoneNumber;

	@Schema(example = "dstv", description = "e.g. dstv, gotv, startimes")
	private String service;

	@Schema(example = "0123456789")
	private String smartcardNumber;

	@Schema(example = "dstv-padi")
	private String variationCode;

	@Schema(example = "3600.00")
	private BigDecimal amount;
}
