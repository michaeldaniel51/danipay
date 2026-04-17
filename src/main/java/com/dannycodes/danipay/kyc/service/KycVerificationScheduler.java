package com.dannycodes.danipay.kyc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class KycVerificationScheduler {

	private final KycVerificationService kycVerificationService;

	@Value("${danipay.kyc.verification.enabled:true}")
	private boolean enabled;

	@Value("${danipay.kyc.verification.batchSize:25}")
	private int batchSize;

	@Scheduled(fixedDelayString = "${danipay.kyc.verification.fixedDelayMs:15000}")
	public void tick() {
		if (!enabled) {
			return;
		}
		kycVerificationService.verifyPendingBatch(batchSize);
	}
}

