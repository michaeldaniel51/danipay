package com.dannycodes.danipay.wallet.dto;

import java.math.BigDecimal;
import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class AdminWalletResponse {
	Long id;
	Long userId;
	String currency;
	String category;
	BigDecimal balance;
	String status;
	String fineractAccountId;
	Instant createdAt;
	Instant updatedAt;
	Long createdBy;
	Long updatedBy;
}

