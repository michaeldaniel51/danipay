package com.dannycodes.danipay.kyc.service;

import static com.dannycodes.danipay.common.csv.Csv.q;
import static com.dannycodes.danipay.common.csv.Csv.v;

import com.dannycodes.danipay.auth.service.ActorAccountService;
import com.dannycodes.danipay.kyc.dto.AdminKycResponse;
import com.dannycodes.danipay.kyc.entity.KycMethod;
import com.dannycodes.danipay.kyc.entity.KycRecord;
import com.dannycodes.danipay.kyc.entity.KycStatus;
import com.dannycodes.danipay.kyc.repository.KycRecordRepository;
import jakarta.persistence.criteria.Predicate;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

@Service
@RequiredArgsConstructor
public class AdminKycQueryService {

	private final KycRecordRepository kycRecordRepository;
	private final ActorAccountService actorAccountService;

	@Transactional(readOnly = true)
	public Page<AdminKycResponse> search(String q, Long userId, KycStatus status, KycMethod method, Instant from, Instant to, int page, int size) {
		Specification<KycRecord> spec = spec(q, userId, status, method, from, to);
		PageRequest pr = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
		return kycRecordRepository.findAll(spec, pr).map(this::toResponse);
	}

	@Transactional(readOnly = true)
	public AdminKycResponse getForUser(Long userId) {
		KycRecord record = kycRecordRepository.findBySubjectId(userId).orElse(null);
		return record == null ? null : toResponse(record);
	}

	public StreamingResponseBody exportCsv(String q, Long userId, KycStatus status, KycMethod method, Instant from, Instant to, int chunkSize) {
		int safeChunk = Math.max(1, Math.min(chunkSize, 10_000));
		Specification<KycRecord> spec = spec(q, userId, status, method, from, to);
		return outputStream -> {
			OutputStreamWriter writer = new OutputStreamWriter(outputStream, StandardCharsets.UTF_8);
			writer.write("id,userId,userEmail,userPhoneNumber,status,method,fullName,dateOfBirth,address,bvnLast4,ninLast4,passportLast4,passportImageUrl,verificationAttempts,nextVerificationAt,lastVerificationAt,lastVerificationError,createdAt,updatedAt,createdBy,updatedBy\n");
			int page = 0;
			while (true) {
				PageRequest pr = PageRequest.of(page, safeChunk, Sort.by(Sort.Direction.DESC, "createdAt"));
				Page<KycRecord> p = kycRecordRepository.findAll(spec, pr);
				for (KycRecord kr : p.getContent()) {
					writer.write(csvLine(kr));
				}
				writer.flush();
				if (!p.hasNext()) {
					break;
				}
				page++;
			}
		};
	}

	private Specification<KycRecord> spec(String query, Long userId, KycStatus status, KycMethod method, Instant from, Instant to) {
		return (root, q0, cb) -> {
			List<Predicate> predicates = new ArrayList<>();
			if (query != null && !query.isBlank()) {
				String trimmed = query.trim();
				if (trimmed.matches("-?\\d+")) {
					predicates.add(cb.equal(root.get("subjectId"), Long.valueOf(trimmed)));
				}
			}
			if (userId != null) {
				predicates.add(cb.equal(root.get("subjectId"), userId));
			}
			if (status != null) {
				predicates.add(cb.equal(root.get("status"), status));
			}
			if (method != null) {
				predicates.add(cb.equal(root.get("method"), method));
			}
			if (from != null) {
				predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), from));
			}
			if (to != null) {
				predicates.add(cb.lessThan(root.get("createdAt"), to));
			}
			return cb.and(predicates.toArray(Predicate[]::new));
		};
	}

	private AdminKycResponse toResponse(KycRecord record) {
		ActorAccountService.ActorAccount actor = null;
		try {
			actor = actorAccountService.get(record.getSubjectId());
		} catch (Exception ignored) {
		}
		return AdminKycResponse.builder()
			.id(record.getId())
			.userId(record.getSubjectId())
			.userEmail(actor == null ? null : actor.email())
			.userPhoneNumber(actor == null ? null : actor.phoneNumber())
			.status(record.getStatus().name())
			.method(record.getMethod() == null ? null : record.getMethod().name())
			.fullName(record.getFullName())
			.dateOfBirth(record.getDateOfBirth())
			.address(record.getAddress())
			.bvnLast4(record.getBvnLast4())
			.ninLast4(record.getNinLast4())
			.passportLast4(record.getPassportLast4())
			.passportImageUrl(record.getPassportImageUrl())
			.verificationAttempts(record.getVerificationAttempts())
			.nextVerificationAt(record.getNextVerificationAt())
			.lastVerificationAt(record.getLastVerificationAt())
			.lastVerificationError(record.getLastVerificationError())
			.createdAt(record.getCreatedAt())
			.updatedAt(record.getUpdatedAt())
			.createdBy(record.getCreatedBy())
			.updatedBy(record.getUpdatedBy())
			.build();
	}

	private String csvLine(KycRecord k) {
		ActorAccountService.ActorAccount actor = null;
		try {
			actor = actorAccountService.get(k.getSubjectId());
		} catch (Exception ignored) {
		}
		String email = actor == null ? null : actor.email();
		String phone = actor == null ? null : actor.phoneNumber();
		String uid = String.valueOf(k.getSubjectId());
		String dob = k.getDateOfBirth() == null ? null : k.getDateOfBirth().toString();
		return k.getId() + ","
			+ uid + ","
			+ q(email) + ","
			+ q(phone) + ","
			+ q(k.getStatus() == null ? null : k.getStatus().name()) + ","
			+ q(k.getMethod() == null ? null : k.getMethod().name()) + ","
			+ q(k.getFullName()) + ","
			+ q(dob) + ","
			+ q(k.getAddress()) + ","
			+ q(k.getBvnLast4()) + ","
			+ q(k.getNinLast4()) + ","
			+ q(k.getPassportLast4()) + ","
			+ q(k.getPassportImageUrl()) + ","
			+ k.getVerificationAttempts() + ","
			+ v(k.getNextVerificationAt()) + ","
			+ v(k.getLastVerificationAt()) + ","
			+ q(k.getLastVerificationError()) + ","
			+ v(k.getCreatedAt()) + ","
			+ v(k.getUpdatedAt()) + ","
			+ v(k.getCreatedBy()) + ","
			+ v(k.getUpdatedBy())
			+ "\n";
	}
}
