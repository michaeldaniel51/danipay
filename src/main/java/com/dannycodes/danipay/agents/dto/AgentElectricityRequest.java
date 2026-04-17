package com.dannycodes.danipay.agents.dto;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class AgentElectricityRequest {
	private String reference;
	private Long agentWalletId;
	private String customerPhoneNumber;
	private String disco;
	private String meterNumber;
	private String meterType;
	private BigDecimal amount;
	private BigDecimal cashCollectedAmount;
}

