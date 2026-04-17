package com.dannycodes.danipay.reports.service;

import com.dannycodes.danipay.bills.entity.BillPaymentStatus;
import com.dannycodes.danipay.bills.repository.BillPaymentRepository;
import com.dannycodes.danipay.partners.entity.OrgMemberRole;
import com.dannycodes.danipay.partners.entity.OrganizationMember;
import com.dannycodes.danipay.partners.repository.OrganizationMemberRepository;
import com.dannycodes.danipay.partners.service.PartnerOrganizationService;
import com.dannycodes.danipay.reports.dto.BillsSummaryResponse;
import com.dannycodes.danipay.reports.dto.OrgBillsSummaryResponse;
import com.dannycodes.danipay.reports.dto.OrgMemberBillsSummaryResponse;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OrgReportsService {

	private final PartnerOrganizationService partnerOrganizationService;
	private final OrganizationMemberRepository organizationMemberRepository;
	private final BillPaymentRepository billPaymentRepository;

	@Transactional(readOnly = true)
	public OrgBillsSummaryResponse billsSummary(Long actorUserId, Instant from, Instant to) {
		OrganizationMember actor = partnerOrganizationService.requireOrgAdminActor(actorUserId);
		Long orgId = actor.getOrganization().getId();

		List<OrganizationMember> members = organizationMemberRepository.findAllByOrganizationIdWithDetails(orgId);
		Map<Long, OrganizationMember> byUserId = new HashMap<>();
		List<Long> performerUserIds = members.stream()
			.filter(m -> m.getRole() == OrgMemberRole.SALES_OFFICER)
			.peek(m -> byUserId.put(m.getUser().getId(), m))
			.map(m -> m.getUser().getId())
			.toList();

		var rows = performerUserIds.isEmpty()
			? List.<BillPaymentRepository.PerformerStatusSummaryRow>of()
			: billPaymentRepository.summarizeByPerformersAndStatus(performerUserIds, from, to);

		class Acc {
			long total = 0;
			long success = 0;
			long failed = 0;
			BigDecimal amount = BigDecimal.ZERO;
			BigDecimal cash = BigDecimal.ZERO;
		}

		Map<Long, Acc> acc = new HashMap<>();

		long orgTotal = 0;
		long orgSuccess = 0;
		long orgFailed = 0;
		BigDecimal orgAmount = BigDecimal.ZERO;
		BigDecimal orgCash = BigDecimal.ZERO;

		for (var r : rows) {
			Long uid = r.getPerformedByUserId();
			Acc a = acc.computeIfAbsent(uid, k -> new Acc());
			a.total += r.getCount();
			a.amount = a.amount.add(r.getTotalAmount());
			a.cash = a.cash.add(r.getTotalCashCollected());
			if (r.getStatus() == BillPaymentStatus.SUCCESS) {
				a.success += r.getCount();
				orgSuccess += r.getCount();
			}
			if (r.getStatus() == BillPaymentStatus.FAILED) {
				a.failed += r.getCount();
				orgFailed += r.getCount();
			}
			orgTotal += r.getCount();
			orgAmount = orgAmount.add(r.getTotalAmount());
			orgCash = orgCash.add(r.getTotalCashCollected());
		}

		List<OrgMemberBillsSummaryResponse> memberSummaries = acc.entrySet().stream().map(e -> {
			OrganizationMember m = byUserId.get(e.getKey());
			Acc a = e.getValue();
			return OrgMemberBillsSummaryResponse.builder()
				.memberId(m == null ? null : m.getId())
				.userId(e.getKey())
				.email(m == null ? null : m.getUser().getEmail())
				.phoneNumber(m == null ? null : m.getUser().getPhoneNumber())
				.memberRole(m == null ? null : m.getRole().name())
				.totalCount(a.total)
				.successCount(a.success)
				.failedCount(a.failed)
				.totalAmount(a.amount)
				.totalCashCollected(a.cash)
				.build();
		}).toList();

		return OrgBillsSummaryResponse.builder()
			.organizationId(orgId)
			.organizationName(actor.getOrganization().getName())
			.total(BillsSummaryResponse.builder()
				.totalCount(orgTotal)
				.successCount(orgSuccess)
				.failedCount(orgFailed)
				.totalAmount(orgAmount)
				.totalCashCollected(orgCash)
				.build())
			.members(memberSummaries)
			.build();
	}
}

