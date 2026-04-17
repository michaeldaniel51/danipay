package com.dannycodes.danipay.agents.dto;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class AgentTvRequest {
	private String reference;
	private Long agentWalletId;
	private String customerPhoneNumber;
	private String service;
	private String smartcardNumber;
	private String variationCode;
	private BigDecimal amount;
	private BigDecimal cashCollectedAmount;
}

