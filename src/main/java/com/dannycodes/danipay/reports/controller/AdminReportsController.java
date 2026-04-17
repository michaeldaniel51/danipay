package com.dannycodes.danipay.reports.controller;

import com.dannycodes.danipay.reports.dto.AdminBillsReportResponse;
import com.dannycodes.danipay.reports.service.AdminReportsAppService;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/reports")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('PERM_REPORT_VIEW')")
public class AdminReportsController {

	private final AdminReportsAppService adminReportsAppService;

	@GetMapping("/bills")
	public AdminBillsReportResponse bills(@RequestParam(required = false) Instant from, @RequestParam(required = false) Instant to) {
		return adminReportsAppService.bills(from, to);
	}

	@GetMapping(value = "/bills.csv", produces = "text/csv")
	public ResponseEntity<byte[]> billsCsv(@RequestParam(required = false) Instant from, @RequestParam(required = false) Instant to) {
		return adminReportsAppService.billsCsv(from, to);
	}
}
