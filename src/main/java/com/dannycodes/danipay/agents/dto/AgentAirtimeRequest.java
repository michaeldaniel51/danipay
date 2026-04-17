package com.dannycodes.danipay.agents.dto;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class AgentAirtimeRequest {
	private String reference;
	private Long agentWalletId;
	private String customerPhoneNumber;
	private String network;
	private BigDecimal amount;
	private BigDecimal cashCollectedAmount;
}

