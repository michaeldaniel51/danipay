package com.dannycodes.danipay.user.dto;

import java.math.BigDecimal;
import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class MeResponse {
	Long userId;
	String email;
	String phoneNumber;
	String firstName;
	String lastName;
	String middleName;
	Instant createdAt;

	String kycStatus;
	String bvnLast4;
	String ninLast4;
	String passportLast4;

	Long walletId;
	String currency;
	BigDecimal balance;
	BigDecimal ledgerBalance;
}
