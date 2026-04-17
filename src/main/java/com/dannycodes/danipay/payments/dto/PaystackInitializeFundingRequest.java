package com.dannycodes.danipay.payments.dto;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class PaystackInitializeFundingRequest {
	private Long walletId;
	private BigDecimal amount;
	private String callbackUrl;
}

