package com.dannycodes.danipay.compliance.limits;

import java.math.BigDecimal;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class TierLimits {
	BigDecimal perTransactionLimit;
	BigDecimal dailyInflowLimit;
	BigDecimal dailyOutflowLimit;
	BigDecimal balanceLimit;
}

