package com.dannycodes.danipay.reports.service;

import com.dannycodes.danipay.agents.service.AgentTeamService;
import com.dannycodes.danipay.bills.entity.BillPaymentStatus;
import com.dannycodes.danipay.bills.repository.BillPaymentRepository;
import com.dannycodes.danipay.partners.entity.OrganizationMember;
import com.dannycodes.danipay.partners.repository.OrganizationMemberRepository;
import com.dannycodes.danipay.reports.dto.BillsSummaryResponse;
import com.dannycodes.danipay.reports.dto.PerformerSummaryResponse;
import com.dannycodes.danipay.reports.dto.TeamBillsSummaryResponse;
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
public class AgentReportsService {

	private final BillsReportingService billsReportingService;
	private final AgentTeamService agentTeamService;
	private final OrganizationMemberRepository organizationMemberRepository;
	private final BillPaymentRepository billPaymentRepository;

	@Transactional(readOnly = true)
	public BillsSummaryResponse myBillsSummary(Long userId, Instant from, Instant to) {
		return billsReportingService.summaryForPerformer(userId, from, to);
	}

	@Transactional(readOnly = true)
	public TeamBillsSummaryResponse myTeamBillsSummary(Long userId, Instant from, Instant to) {
		agentTeamService.mySubordinates(userId); // validates TEAM_LEAD/ADMIN/OWNER
		OrganizationMember me = agentTeamService.requireSingleMembership(userId);
		List<OrganizationMember> subs = organizationMemberRepository.findAllByOrganizationIdAndSupervisorIdWithDetails(
			me.getOrganization().getId(), me.getId());

		if (subs.isEmpty()) {
			return TeamBillsSummaryResponse.builder()
				.total(BillsSummaryResponse.builder()
					.totalCount(0)
					.successCount(0)
					.failedCount(0)
					.totalAmount(BigDecimal.ZERO)
					.totalCashCollected(BigDecimal.ZERO)
					.build())
				.performers(List.of())
				.build();
		}

		List<Long> performerIds = subs.stream().map(m -> m.getUser().getId()).toList();
		var rows = billPaymentRepository.summarizeByPerformersAndStatus(performerIds, from, to);

		class Acc {
			long count = 0;
			BigDecimal amount = BigDecimal.ZERO;
			BigDecimal cash = BigDecimal.ZERO;
		}

		Map<Long, Acc> acc = new HashMap<>();
		long successCount = 0;
		long failedCount = 0;
		long totalCount = 0;
		BigDecimal totalAmount = BigDecimal.ZERO;
		BigDecimal totalCash = BigDecimal.ZERO;

		for (var r : rows) {
			Long pid = r.getPerformedByUserId();
			Acc a = acc.computeIfAbsent(pid, k -> new Acc());
			a.count += r.getCount();
			a.amount = a.amount.add(r.getTotalAmount());
			a.cash = a.cash.add(r.getTotalCashCollected());

			totalCount += r.getCount();
			totalAmount = totalAmount.add(r.getTotalAmount());
			totalCash = totalCash.add(r.getTotalCashCollected());
			if (r.getStatus() == BillPaymentStatus.SUCCESS) {
				successCount += r.getCount();
			}
			if (r.getStatus() == BillPaymentStatus.FAILED) {
				failedCount += r.getCount();
			}
		}

		List<PerformerSummaryResponse> performers = acc.entrySet().stream()
			.map(e -> PerformerSummaryResponse.builder()
				.userId(e.getKey())
				.count(e.getValue().count)
				.totalAmount(e.getValue().amount)
				.totalCashCollected(e.getValue().cash)
				.build())
			.toList();

		return TeamBillsSummaryResponse.builder()
			.total(BillsSummaryResponse.builder()
				.totalCount(totalCount)
				.successCount(successCount)
				.failedCount(failedCount)
				.totalAmount(totalAmount)
				.totalCashCollected(totalCash)
				.build())
			.performers(performers)
			.build();
	}
}

