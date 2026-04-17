package com.dannycodes.danipay.approvals.controller;

import com.dannycodes.danipay.approvals.dto.ApprovalResponse;
import com.dannycodes.danipay.approvals.dto.DecisionRequest;
import com.dannycodes.danipay.approvals.dto.TierUpgradeApprovalRequest;
import com.dannycodes.danipay.approvals.dto.TransactionReversalApprovalRequest;
import com.dannycodes.danipay.approvals.entity.ApprovalType;
import com.dannycodes.danipay.approvals.entity.ApprovalStatus;
import com.dannycodes.danipay.approvals.service.ApprovalsAppService;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/approvals")
@RequiredArgsConstructor
public class ApprovalsController {

	private final ApprovalsAppService approvalsAppService;

	@GetMapping("/pending")
	@PreAuthorize("hasAuthority('PERM_APPROVAL_VIEW')")
	public List<ApprovalResponse> pending(HttpServletRequest httpRequest) {
		return approvalsAppService.pending(httpRequest);
	}

	@GetMapping
	@PreAuthorize("hasAuthority('PERM_APPROVAL_VIEW')")
	public Page<ApprovalResponse> list(
		@RequestParam(required = false) ApprovalStatus status,
		@RequestParam(required = false) ApprovalType type,
		@RequestParam(required = false) Long makerUserId,
		@RequestParam(required = false) Long checkerUserId,
		@RequestParam(required = false) Instant from,
		@RequestParam(required = false) Instant to,
		@RequestParam(defaultValue = "0") int page,
		@RequestParam(defaultValue = "50") int size,
		HttpServletRequest httpRequest
	) {
		return approvalsAppService.list(status, type, makerUserId, checkerUserId, from, to, page, size, httpRequest);
	}

	@PostMapping("/tier-upgrade")
	@PreAuthorize("hasAuthority('PERM_APPROVAL_CREATE')")
	public ApprovalResponse requestTierUpgrade(@RequestBody TierUpgradeApprovalRequest body, HttpServletRequest httpRequest) {
		return approvalsAppService.requestTierUpgrade(body.getUserId(), body.getTargetTier(), body.getNote(), httpRequest);
	}

	@PostMapping("/reversal")
	@PreAuthorize("hasAuthority('PERM_APPROVAL_CREATE')")
	public ApprovalResponse requestReversal(@RequestBody TransactionReversalApprovalRequest body, HttpServletRequest httpRequest) {
		return approvalsAppService.requestReversal(body.getTransactionReference(), body.getNote(), httpRequest);
	}

	@PostMapping("/{id}/approve")
	@PreAuthorize("hasAuthority('PERM_APPROVAL_DECIDE')")
	public ApprovalResponse approve(@PathVariable Long id, @RequestBody DecisionRequest body, HttpServletRequest httpRequest) {
		return approvalsAppService.approve(id, body.getNote(), httpRequest);
	}

	@PostMapping("/{id}/reject")
	@PreAuthorize("hasAuthority('PERM_APPROVAL_DECIDE')")
	public ApprovalResponse reject(@PathVariable Long id, @RequestBody DecisionRequest body, HttpServletRequest httpRequest) {
		return approvalsAppService.reject(id, body.getNote(), httpRequest);
	}
}
