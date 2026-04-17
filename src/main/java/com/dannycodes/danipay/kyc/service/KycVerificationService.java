package com.dannycodes.danipay.kyc.service;

import com.dannycodes.danipay.common.crypto.CryptoService;
import com.dannycodes.danipay.compliance.entity.CustomerProfile;
import com.dannycodes.danipay.compliance.entity.KycTier;
import com.dannycodes.danipay.compliance.repository.CustomerProfileRepository;
import com.dannycodes.danipay.kyc.entity.KycMethod;
import com.dannycodes.danipay.kyc.entity.KycRecord;
import com.dannycodes.danipay.kyc.entity.KycStatus;
import com.dannycodes.danipay.kyc.repository.KycRecordRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class KycVerificationService {

	private final KycRecordRepository kycRecordRepository;
	private final CryptoService cryptoService;
	private final KycVerifier kycVerifier;
	private final CustomerProfileRepository customerProfileRepository;

	@Value("${danipay.kyc.verification.maxAttempts:10}")
	private int maxAttempts;

	@Value("${danipay.kyc.verification.initialBackoffSeconds:60}")
	private int initialBackoffSeconds;

	@Transactional
	public int verifyPendingBatch(int batchSize) {
		Instant now = Instant.now();
		List<KycRecord> pending = kycRecordRepository.findPendingForVerification(KycStatus.PENDING, now, PageRequest.of(0, batchSize));
		for (KycRecord record : pending) {
			verifyOne(record);
		}
		return pending.size();
	}

	private void verifyOne(KycRecord record) {
		record.setLastVerificationAt(Instant.now());
		record.setVerificationAttempts(record.getVerificationAttempts() + 1);

		if (record.getVerificationAttempts() > maxAttempts) {
			record.setStatus(KycStatus.REJECTED);
			record.setLastVerificationError("max_attempts_exceeded");
			kycRecordRepository.save(record);
			return;
		}

		try {
			boolean verified = switch (record.getMethod()) {
				case BVN_NIN -> {
					String bvn = cryptoService.decrypt(record.getBvnEncrypted());
					String nin = cryptoService.decrypt(record.getNinEncrypted());
					yield kycVerifier.verifyWithBvnAndNin(record.getFullName(), record.getDateOfBirth(), bvn, nin);
				}
				case PASSPORT -> {
					String passport = cryptoService.decrypt(record.getPassportNumberEncrypted());
					yield kycVerifier.verifyWithPassport(record.getFullName(), record.getDateOfBirth(), passport);
				}
			};

			record.setLastVerificationError(null);
			record.setNextVerificationAt(null);
			record.setStatus(verified ? KycStatus.VERIFIED : KycStatus.REJECTED);
			kycRecordRepository.save(record);

			if (verified) {
				upgradeTier(record.getSubjectId());
			}
		} catch (Exception e) {
			record.setStatus(KycStatus.PENDING);
			record.setLastVerificationError("provider_error");
			record.setNextVerificationAt(nextAttemptTime(record.getVerificationAttempts()));
			kycRecordRepository.save(record);
		}
	}

	private void upgradeTier(Long userId) {
		CustomerProfile profile = customerProfileRepository.findBySubjectId(userId).orElse(null);
		if (profile == null) {
			return;
		}
		if (profile.getTier() == KycTier.TIER_0) {
			profile.setTier(KycTier.TIER_1);
			customerProfileRepository.save(profile);
		}
	}

	private Instant nextAttemptTime(int attempts) {
		long backoffSeconds = (long) initialBackoffSeconds * (long) Math.pow(2, Math.min(attempts - 1, 6));
		return Instant.now().plus(backoffSeconds, ChronoUnit.SECONDS);
	}
}
