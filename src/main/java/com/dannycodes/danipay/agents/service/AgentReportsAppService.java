package com.dannycodes.danipay.agents.service;

import com.dannycodes.danipay.audit.service.AuditService;
import com.dannycodes.danipay.common.web.CsvResponse;
import com.dannycodes.danipay.reports.dto.BillsSummaryResponse;
import com.dannycodes.danipay.reports.dto.TeamBillsSummaryResponse;
import com.dannycodes.danipay.reports.service.AgentReportsService;
import com.dannycodes.danipay.reports.service.CsvExportService;
import com.dannycodes.danipay.security.CurrentUser;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AgentReportsAppService {

	private final AgentReportsService agentReportsService;
	private final AuditService auditService;
	private final CsvExportService csvExportService;

	public BillsSummaryResponse mySummary(Instant from, Instant to) {
		Long userId = CurrentUser.id();
		auditService.log(userId, "AGENT_REPORT_SUMMARY", "Report", "bills", null, java.util.Map.of());
		return agentReportsService.myBillsSummary(userId, from, to);
	}

	public ResponseEntity<byte[]> mySummaryCsv(Instant from, Instant to) {
		BillsSummaryResponse report = mySummary(from, to);
		String csv = csvExportService.billsSummary(report);
		return CsvResponse.download("agent-bills-summary.csv", csv);
	}

	public TeamBillsSummaryResponse myTeamSummary(Instant from, Instant to) {
		Long userId = CurrentUser.id();
		auditService.log(userId, "AGENT_REPORT_TEAM_SUMMARY", "Report", "bills", null, java.util.Map.of());
		return agentReportsService.myTeamBillsSummary(userId, from, to);
	}

	public ResponseEntity<byte[]> myTeamSummaryCsv(Instant from, Instant to) {
		TeamBillsSummaryResponse report = myTeamSummary(from, to);
		String csv = csvExportService.teamBillsSummary(report);
		return CsvResponse.download("team-bills-summary.csv", csv);
	}
}

