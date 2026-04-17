package com.dannycodes.danipay.approvals.service;

import com.dannycodes.danipay.approvals.dto.ApprovalResponse;
import com.dannycodes.danipay.approvals.entity.ApprovalRequest;
import com.dannycodes.danipay.approvals.entity.ApprovalStatus;
import com.dannycodes.danipay.approvals.entity.ApprovalType;
import com.dannycodes.danipay.audit.service.AuditService;
import com.dannycodes.danipay.security.CurrentUser;
import jakarta.persistence.criteria.Predicate;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ApprovalsAppService {

	private final ApprovalService approvalService;
	private final AuditService auditService;

	public List<ApprovalResponse> pending(HttpServletRequest httpRequest) {
		Long userId = CurrentUser.id();
		List<ApprovalRequest> pending = approvalService.pending();
		auditService.log(userId, "APPROVALS_LIST_PENDING", "ApprovalRequest", null, httpRequest, Map.of(
			"count", pending.size()
		));
		return pending.stream().map(this::toResponse).toList();
	}

	public Page<ApprovalResponse> list(
		ApprovalStatus status,
		ApprovalType type,
		Long makerUserId,
		Long checkerUserId,
		Instant from,
		Instant to,
		int page,
		int size,
		HttpServletRequest httpRequest
	) {
		if (size < 1 || size > 200) {
			throw new IllegalArgumentException("size must be between 1 and 200");
		}
		Specification<ApprovalRequest> spec = (root, query, cb) -> {
			List<Predicate> predicates = new ArrayList<>();
			if (status != null) {
				predicates.add(cb.equal(root.get("status"), status));
			}
			if (type != null) {
				predicates.add(cb.equal(root.get("type"), type));
			}
			if (makerUserId != null) {
				predicates.add(cb.equal(root.get("makerUserId"), makerUserId));
			}
			if (checkerUserId != null) {
				predicates.add(cb.equal(root.get("checkerUserId"), checkerUserId));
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
		Page<ApprovalResponse> res = approvalService.list(spec, pr).map(this::toResponse);
		Long userId = CurrentUser.id();
		auditService.log(userId, "APPROVALS_LIST", "ApprovalRequest", null, httpRequest, Map.of(
			"page", page,
			"size", size,
			"count", res.getNumberOfElements()
		));
		return res;
	}

	public ApprovalResponse requestTierUpgrade(Long userId, String targetTier, String note, HttpServletRequest httpRequest) {
		Long makerUserId = CurrentUser.id();
		ApprovalRequest req = approvalService.create(makerUserId, ApprovalType.TIER_UPGRADE, Map.of(
			"userId", userId,
			"targetTier", targetTier
		), note);
		auditService.log(makerUserId, "APPROVAL_CREATE_TIER_UPGRADE", "ApprovalRequest", String.valueOf(req.getId()), httpRequest, Map.of());
		return toResponse(req);
	}

	public ApprovalResponse requestReversal(String transactionReference, String note, HttpServletRequest httpRequest) {
		Long makerUserId = CurrentUser.id();
		ApprovalRequest req = approvalService.create(makerUserId, ApprovalType.TRANSACTION_REVERSAL, Map.of(
			"transactionReference", transactionReference
		), note);
		auditService.log(makerUserId, "APPROVAL_CREATE_REVERSAL", "ApprovalRequest", String.valueOf(req.getId()), httpRequest, Map.of());
		return toResponse(req);
	}

	public ApprovalResponse approve(Long id, String note, HttpServletRequest httpRequest) {
		Long checkerUserId = CurrentUser.id();
		ApprovalRequest req = approvalService.approve(checkerUserId, id, note);
		auditService.log(checkerUserId, "APPROVAL_APPROVE", "ApprovalRequest", String.valueOf(req.getId()), httpRequest, Map.of(
			"status", req.getStatus().name()
		));
		return toResponse(req);
	}

	public ApprovalResponse reject(Long id, String note, HttpServletRequest httpRequest) {
		Long checkerUserId = CurrentUser.id();
		ApprovalRequest req = approvalService.reject(checkerUserId, id, note);
		auditService.log(checkerUserId, "APPROVAL_REJECT", "ApprovalRequest", String.valueOf(req.getId()), httpRequest, Map.of(
			"status", req.getStatus().name()
		));
		return toResponse(req);
	}

	private ApprovalResponse toResponse(ApprovalRequest req) {
		return ApprovalResponse.builder()
			.id(req.getId())
			.type(req.getType().name())
			.status(req.getStatus().name())
			.makerUserId(req.getMakerUserId())
			.checkerUserId(req.getCheckerUserId())
			.payloadJson(req.getPayloadJson())
			.decisionNote(req.getDecisionNote())
			.executionResultJson(req.getExecutionResultJson())
			.failureReason(req.getFailureReason())
			.createdAt(req.getCreatedAt())
			.decidedAt(req.getDecidedAt())
			.executedAt(req.getExecutedAt())
			.build();
	}
}

