package com.dannycodes.danipay.approvals.service;

import com.dannycodes.danipay.approvals.entity.ApprovalRequest;
import com.dannycodes.danipay.approvals.entity.ApprovalStatus;
import com.dannycodes.danipay.approvals.entity.ApprovalType;
import com.dannycodes.danipay.approvals.repository.ApprovalRequestRepository;
import com.dannycodes.danipay.common.web.ConflictException;
import com.dannycodes.danipay.common.web.NotFoundException;
import com.dannycodes.danipay.compliance.entity.CustomerProfile;
import com.dannycodes.danipay.compliance.entity.KycTier;
import com.dannycodes.danipay.compliance.repository.CustomerProfileRepository;
import com.dannycodes.danipay.transaction.entity.Transaction;
import com.dannycodes.danipay.transaction.entity.TransactionStatus;
import com.dannycodes.danipay.transaction.entity.TransactionType;
import com.dannycodes.danipay.transaction.repository.TransactionRepository;
import com.dannycodes.danipay.wallet.service.WalletEngineService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ApprovalService {

	private final ApprovalRequestRepository approvalRequestRepository;
	private final ObjectMapper objectMapper;
	private final CustomerProfileRepository customerProfileRepository;
	private final TransactionRepository transactionRepository;
	private final WalletEngineService walletEngineService;

	@Transactional
	public ApprovalRequest create(Long makerUserId, ApprovalType type, Map<String, Object> payload, String note) {
		String json;
		try {
			json = objectMapper.writeValueAsString(payload);
		} catch (Exception e) {
			throw new IllegalArgumentException("Invalid payload");
		}

		return approvalRequestRepository.save(ApprovalRequest.builder()
			.type(type)
			.status(ApprovalStatus.PENDING)
			.makerUserId(makerUserId)
			.payloadJson(json)
			.decisionNote(note)
			.build());
	}

	@Transactional(readOnly = true)
	public List<ApprovalRequest> pending() {
		return approvalRequestRepository.findByStatusOrderByCreatedAtAsc(ApprovalStatus.PENDING);
	}

	@Transactional(readOnly = true)
	public Page<ApprovalRequest> list(Specification<ApprovalRequest> spec, Pageable pageable) {
		return approvalRequestRepository.findAll(spec, pageable);
	}

	@Transactional
	public ApprovalRequest approve(Long checkerUserId, Long requestId, String note) {
		ApprovalRequest req = approvalRequestRepository.findById(requestId)
			.orElseThrow(() -> new NotFoundException("Approval request not found: " + requestId));

		if (req.getStatus() != ApprovalStatus.PENDING) {
			throw new ConflictException("Approval request is not pending");
		}

		req.setStatus(ApprovalStatus.APPROVED);
		req.setCheckerUserId(checkerUserId);
		req.setDecisionNote(note);
		req.setDecidedAt(Instant.now());
		req = approvalRequestRepository.save(req);

		try {
			execute(req);
			req.setStatus(ApprovalStatus.EXECUTED);
			req.setExecutedAt(Instant.now());
		} catch (Exception e) {
			req.setStatus(ApprovalStatus.FAILED);
			req.setFailureReason(e.getMessage());
		}

		return approvalRequestRepository.save(req);
	}

	@Transactional
	public ApprovalRequest reject(Long checkerUserId, Long requestId, String note) {
		ApprovalRequest req = approvalRequestRepository.findById(requestId)
			.orElseThrow(() -> new NotFoundException("Approval request not found: " + requestId));

		if (req.getStatus() != ApprovalStatus.PENDING) {
			throw new ConflictException("Approval request is not pending");
		}

		req.setStatus(ApprovalStatus.REJECTED);
		req.setCheckerUserId(checkerUserId);
		req.setDecisionNote(note);
		req.setDecidedAt(Instant.now());
		return approvalRequestRepository.save(req);
	}

	private void execute(ApprovalRequest req) throws Exception {
		Map<?, ?> payload = objectMapper.readValue(req.getPayloadJson(), Map.class);
		switch (req.getType()) {
			case TIER_UPGRADE -> executeTierUpgrade(req, payload);
			case TRANSACTION_REVERSAL -> executeTransactionReversal(req, payload);
		}
	}

	private void executeTierUpgrade(ApprovalRequest req, Map<?, ?> payload) throws Exception {
		Long userId = asLong(payload.get("userId"));
		String tierStr = asString(payload.get("targetTier"));
		if (userId == null || tierStr == null) {
			throw new IllegalArgumentException("Missing userId/targetTier");
		}
		KycTier target = KycTier.valueOf(tierStr);

		CustomerProfile profile = customerProfileRepository.findBySubjectId(userId)
			.orElseThrow(() -> new NotFoundException("Profile not found for user: " + userId));

		if (profile.getTier().ordinal() >= target.ordinal()) {
			throw new ConflictException("User already at tier " + profile.getTier());
		}

		profile.setTier(target);
		customerProfileRepository.save(profile);
		req.setExecutionResultJson(objectMapper.writeValueAsString(Map.of(
			"userId", userId,
			"tier", target.name()
		)));
	}

	private void executeTransactionReversal(ApprovalRequest req, Map<?, ?> payload) throws Exception {
		String reference = asString(payload.get("transactionReference"));
		if (reference == null || reference.isBlank()) {
			throw new IllegalArgumentException("Missing transactionReference");
		}

		Transaction tx = transactionRepository.findByReference(reference)
			.orElseThrow(() -> new NotFoundException("Transaction not found: " + reference));

		if (tx.getStatus() != TransactionStatus.SUCCESS) {
			throw new ConflictException("Only SUCCESS transactions can be reversed");
		}
		if (tx.getType() != TransactionType.TRANSFER && tx.getType() != TransactionType.BILL_PAYMENT) {
			throw new ConflictException("Only TRANSFER and BILL_PAYMENT can be reversed in MVP");
		}
		if (tx.getFromWalletId() == null) {
			throw new ConflictException("Transaction has no debit wallet");
		}

		String reversalRef = "REV-" + reference + "-" + UUID.randomUUID().toString().substring(0, 8);
		walletEngineService.creditReversal(reversalRef, tx.getFromWalletId(), tx.getAmount(), tx.getCurrency(),
			"Reversal of " + reference);
		tx.setStatus(TransactionStatus.REVERSED);
		transactionRepository.save(tx);

		req.setExecutionResultJson(objectMapper.writeValueAsString(Map.of(
			"originalReference", reference,
			"reversalReference", reversalRef,
			"walletId", tx.getFromWalletId()
		)));
	}

	private Long asLong(Object v) {
		if (v == null) return null;
		if (v instanceof Number n) return n.longValue();
		return Long.valueOf(String.valueOf(v));
	}

	private String asString(Object v) {
		return v == null ? null : String.valueOf(v);
	}
}
