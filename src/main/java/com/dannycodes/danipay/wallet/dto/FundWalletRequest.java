package com.dannycodes.danipay.wallet.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import lombok.Data;

@Data
@Schema(name = "FundWalletRequest", description = "Wallet funding payload")
public class FundWalletRequest {
	@Schema(example = "FUND-202603301200")
	private String reference;

	@Schema(example = "1500.00")
	private BigDecimal amount;
}
