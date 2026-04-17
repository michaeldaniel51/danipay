package com.dannycodes.danipay.kyc.service;

import com.dannycodes.danipay.auth.service.ActorAccountService;
import com.dannycodes.danipay.common.crypto.CryptoService;
import com.dannycodes.danipay.common.web.ConflictException;
import com.dannycodes.danipay.kyc.entity.KycRecord;
import com.dannycodes.danipay.kyc.entity.KycMethod;
import com.dannycodes.danipay.kyc.entity.KycStatus;
import com.dannycodes.danipay.kyc.repository.KycRecordRepository;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class KycService {

	private final ActorAccountService actorAccountService;
	private final KycRecordRepository kycRecordRepository;
	private final CryptoService cryptoService;

	@Transactional
	public KycRecord submit(Long subjectId, String fullName, java.time.LocalDate dateOfBirth, String address, String bvn,
		String nin, String passportNumber, String passportImageUrl) {
		actorAccountService.get(subjectId);

		boolean hasBvnNin = bvn != null && !bvn.isBlank() && nin != null && !nin.isBlank();
		boolean hasPassport = passportNumber != null && !passportNumber.isBlank();

		if (!hasBvnNin && !hasPassport) {
			throw new IllegalArgumentException("Provide BVN+NIN, or international passportNumber");
		}
		if ((bvn != null && !bvn.isBlank()) ^ (nin != null && !nin.isBlank())) {
			throw new IllegalArgumentException("Provide both BVN and NIN together");
		}
		if (hasBvnNin && (bvn.length() < 4 || nin.length() < 4)) {
			throw new IllegalArgumentException("bvn and nin must be at least 4 characters");
		}
		if (hasPassport && passportNumber.length() < 4) {
			throw new IllegalArgumentException("passportNumber must be at least 4 characters");
		}

		KycRecord record = kycRecordRepository.findBySubjectId(subjectId).orElse(null);
		if (record != null && record.getStatus() == KycStatus.VERIFIED) {
			throw new ConflictException("KYC already verified");
		}

		String bvnEncrypted = hasBvnNin ? cryptoService.encrypt(bvn) : null;
		String ninEncrypted = hasBvnNin ? cryptoService.encrypt(nin) : null;
		String passportEncrypted = hasPassport ? cryptoService.encrypt(passportNumber) : null;

		if (record == null) {
			record = KycRecord.builder()
				.subjectId(subjectId)
				.status(KycStatus.PENDING)
				.method(hasBvnNin ? KycMethod.BVN_NIN : KycMethod.PASSPORT)
				.verificationAttempts(0)
				.build();
		}

		record.setMethod(hasBvnNin ? KycMethod.BVN_NIN : KycMethod.PASSPORT);
		record.setFullName(fullName);
		record.setDateOfBirth(dateOfBirth);
		record.setAddress(address);
		record.setBvnEncrypted(bvnEncrypted);
		record.setNinEncrypted(ninEncrypted);
		record.setPassportNumberEncrypted(passportEncrypted);
		record.setPassportImageUrl(passportImageUrl);

		record.setBvnLast4(hasBvnNin ? bvn.substring(bvn.length() - 4) : null);
		record.setNinLast4(hasBvnNin ? nin.substring(nin.length() - 4) : null);
		record.setPassportLast4(hasPassport ? passportNumber.substring(passportNumber.length() - 4) : null);
		record.setStatus(KycStatus.PENDING);

		record.setLastVerificationError(null);
		record.setNextVerificationAt(null);
		return kycRecordRepository.save(record);
	}

	@Transactional(readOnly = true)
	public KycRecord getForUser(Long subjectId) {
		return kycRecordRepository.findBySubjectId(subjectId).orElse(null);
	}

	@Transactional
	public KycRecord overrideStatus(Long subjectId, KycStatus status, String note) {
		if (subjectId == null) {
			throw new IllegalArgumentException("userId is required");
		}
		if (status == null) {
			throw new IllegalArgumentException("status is required");
		}
		KycRecord record = kycRecordRepository.findBySubjectId(subjectId)
			.orElseThrow(() -> new com.dannycodes.danipay.common.web.NotFoundException("KYC record not found for user: " + subjectId));
		record.setStatus(status);
		record.setLastVerificationAt(Instant.now());
		if (note != null && !note.isBlank()) {
			record.setLastVerificationError(note);
		}
		record.setNextVerificationAt(null);
		return kycRecordRepository.save(record);
	}
}
