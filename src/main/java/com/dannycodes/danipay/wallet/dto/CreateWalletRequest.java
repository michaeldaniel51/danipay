package com.dannycodes.danipay.wallet.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(name = "CreateWalletRequest", description = "Wallet creation payload")
public class CreateWalletRequest {
	@Schema(example = "NGN")
	private String currency;
}
