package com.dannycodes.danipay.transaction.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
@Schema(name = "TransactionResponse", description = "Transaction details")
public class TransactionResponse {
	@Schema(example = "11")
	Long id;

	@Schema(example = "TRF-202603301205")
	String reference;

	@Schema(example = "TRANSFER")
	String type;

	@Schema(example = "SUCCESS")
	String status;

	@Schema(example = "500.00")
	BigDecimal amount;

	@Schema(example = "NGN")
	String currency;

	@Schema(example = "1")
	Long fromWalletId;

	@Schema(example = "2")
	Long toWalletId;

	@Schema(example = "Wallet transfer")
	String narration;

	@Schema(example = "2026-03-30T12:16:00Z")
	Instant createdAt;
}
