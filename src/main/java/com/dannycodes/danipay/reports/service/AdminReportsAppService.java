package com.dannycodes.danipay.reports.service;

import com.dannycodes.danipay.audit.service.AuditService;
import com.dannycodes.danipay.common.web.CsvResponse;
import com.dannycodes.danipay.reports.dto.AdminBillsReportResponse;
import com.dannycodes.danipay.security.CurrentUser;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminReportsAppService {

	private final AdminReportsService adminReportsService;
	private final AuditService auditService;
	private final CsvExportService csvExportService;

	public AdminBillsReportResponse bills(Instant from, Instant to) {
		Long adminUserId = CurrentUser.id();
		auditService.log(adminUserId, "ADMIN_REPORT_BILLS", "Report", "bills", null, java.util.Map.of());
		return adminReportsService.bills(from, to);
	}

	public ResponseEntity<byte[]> billsCsv(Instant from, Instant to) {
		AdminBillsReportResponse report = bills(from, to);
		String csv = csvExportService.adminBillsReport(report);
		return CsvResponse.download("admin-bills-report.csv", csv);
	}
}

