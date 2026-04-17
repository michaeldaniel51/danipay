package com.dannycodes.danipay.bills.dto;

import java.math.BigDecimal;
import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class AdminBillPaymentResponse {
	Long id;
	String reference;
	String billType;
	String provider;
	String payerType;
	Long performedByUserId;
	String phoneNumber;
	String network;
	String serviceId;
	String variationCode;
	String customerId;
	BigDecimal amount;
	BigDecimal cashCollectedAmount;
	String cashCollectedCurrency;
	String status;
	String providerReference;
	Instant createdAt;
	Instant updatedAt;
	Long createdBy;
	Long updatedBy;
}

