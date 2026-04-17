package com.dannycodes.danipay.transfer.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import lombok.Data;

@Data
@Schema(name = "TransferRequest", description = "Wallet transfer payload")
public class TransferRequest {
	@Schema(example = "TRF-202603301205")
	private String reference;

	@Schema(example = "1", description = "Optional for self-service transfer")
	private Long fromWalletId;

	@Schema(example = "2")
	private Long toWalletId;

	@Schema(example = "500.00")
	private BigDecimal amount;
}
