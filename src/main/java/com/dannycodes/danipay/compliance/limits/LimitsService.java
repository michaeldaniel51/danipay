package com.dannycodes.danipay.compliance.limits;

import com.dannycodes.danipay.compliance.entity.KycTier;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;

@Service
public class LimitsService {

	public TierLimits limitsFor(KycTier tier) {
		if (tier == null) {
			tier = KycTier.TIER_0;
		}
		return switch (tier) {
			case TIER_0 -> TierLimits.builder()
				.perTransactionLimit(new BigDecimal("20000.00"))
				.dailyInflowLimit(new BigDecimal("50000.00"))
				.dailyOutflowLimit(new BigDecimal("50000.00"))
				.balanceLimit(new BigDecimal("50000.00"))
				.build();
			case TIER_1 -> TierLimits.builder()
				.perTransactionLimit(new BigDecimal("100000.00"))
				.dailyInflowLimit(new BigDecimal("200000.00"))
				.dailyOutflowLimit(new BigDecimal("200000.00"))
				.balanceLimit(new BigDecimal("300000.00"))
				.build();
			case TIER_2, TIER_3 -> TierLimits.builder()
				.perTransactionLimit(new BigDecimal("1000000.00"))
				.dailyInflowLimit(new BigDecimal("5000000.00"))
				.dailyOutflowLimit(new BigDecimal("5000000.00"))
				.balanceLimit(new BigDecimal("10000000.00"))
				.build();
		};
	}
}

