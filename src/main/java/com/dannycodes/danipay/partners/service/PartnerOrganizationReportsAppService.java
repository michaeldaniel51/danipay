package com.dannycodes.danipay.partners.service;

import com.dannycodes.danipay.audit.service.AuditService;
import com.dannycodes.danipay.common.web.CsvResponse;
import com.dannycodes.danipay.reports.dto.OrgBillsSummaryResponse;
import com.dannycodes.danipay.reports.service.CsvExportService;
import com.dannycodes.danipay.reports.service.OrgReportsService;
import com.dannycodes.danipay.security.CurrentUser;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PartnerOrganizationReportsAppService {

	private final OrgReportsService orgReportsService;
	private final AuditService auditService;
	private final CsvExportService csvExportService;

	public OrgBillsSummaryResponse billsSummary(Instant from, Instant to) {
		Long actorUserId = CurrentUser.id();
		OrgBillsSummaryResponse report = orgReportsService.billsSummary(actorUserId, from, to);
		auditService.log(actorUserId, "ORG_REPORT_BILLS_SUMMARY", "Organization", String.valueOf(report.getOrganizationId()), null,
			java.util.Map.of());
		return report;
	}

	public ResponseEntity<byte[]> billsSummaryCsv(Instant from, Instant to) {
		OrgBillsSummaryResponse report = billsSummary(from, to);
		String csv = csvExportService.orgBillsSummary(report);
		return CsvResponse.download("org-bills-summary.csv", csv);
	}
}

