package com.dannycodes.danipay.audit.service;

import com.dannycodes.danipay.audit.dto.AuditLogResponse;
import com.dannycodes.danipay.audit.entity.AuditLog;
import com.dannycodes.danipay.audit.repository.AuditLogRepository;
import jakarta.persistence.criteria.Predicate;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminAuditQueryService {

	private final AuditLogRepository auditLogRepository;

	public Page<AuditLogResponse> logs(
		Long userId,
		String action,
		String entityType,
		String entityId,
		Instant from,
		Instant to,
		int page,
		int size
	) {
		if (size < 1 || size > 200) {
			throw new IllegalArgumentException("size must be between 1 and 200");
		}

		Specification<AuditLog> spec = (root, query, cb) -> {
			List<Predicate> predicates = new ArrayList<>();
			if (userId != null) {
				predicates.add(cb.equal(root.get("userId"), userId));
			}
			if (action != null && !action.isBlank()) {
				predicates.add(cb.equal(root.get("action"), action.trim()));
			}
			if (entityType != null && !entityType.isBlank()) {
				predicates.add(cb.equal(root.get("entityType"), entityType.trim()));
			}
			if (entityId != null && !entityId.isBlank()) {
				predicates.add(cb.equal(root.get("entityId"), entityId.trim()));
			}
			if (from != null) {
				predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), from));
			}
			if (to != null) {
				predicates.add(cb.lessThan(root.get("createdAt"), to));
			}
			return cb.and(predicates.toArray(Predicate[]::new));
		};

		PageRequest pr = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
		return auditLogRepository.findAll(spec, pr).map(this::toResponse);
	}

	private AuditLogResponse toResponse(AuditLog log) {
		return AuditLogResponse.builder()
			.id(log.getId())
			.userId(log.getUserId())
			.action(log.getAction())
			.entityType(log.getEntityType())
			.entityId(log.getEntityId())
			.ipAddress(log.getIpAddress())
			.userAgent(log.getUserAgent())
			.metadataJson(log.getMetadataJson())
			.createdAt(log.getCreatedAt())
			.build();
	}
}


