package com.dannycodes.danipay.wallet.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
@Schema(name = "WalletResponse", description = "Wallet details")
public class WalletResponse {
	@Schema(example = "1")
	Long id;

	@Schema(example = "1")
	Long userId;

	@Schema(example = "NGN")
	String currency;

	@Schema(example = "1500.00")
	BigDecimal balance;

	@Schema(example = "1500.00")
	BigDecimal ledgerBalance;

	@Schema(example = "ACTIVE")
	String status;

	@Schema(example = "2026-03-30T12:15:00Z")
	Instant createdAt;
}
