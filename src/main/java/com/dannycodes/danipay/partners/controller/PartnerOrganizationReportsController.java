package com.dannycodes.danipay.partners.controller;

import com.dannycodes.danipay.reports.dto.OrgBillsSummaryResponse;
import com.dannycodes.danipay.partners.service.PartnerOrganizationReportsAppService;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/partners/org/reports")
@RequiredArgsConstructor
@PreAuthorize("hasRole('AGENT')")
public class PartnerOrganizationReportsController {

	private final PartnerOrganizationReportsAppService partnerOrganizationReportsAppService;

	@GetMapping("/bills-summary")
	public OrgBillsSummaryResponse billsSummary(@RequestParam(required = false) Instant from, @RequestParam(required = false) Instant to) {
		return partnerOrganizationReportsAppService.billsSummary(from, to);
	}

	@GetMapping(value = "/bills-summary.csv", produces = "text/csv")
	public ResponseEntity<byte[]> billsSummaryCsv(@RequestParam(required = false) Instant from, @RequestParam(required = false) Instant to) {
		return partnerOrganizationReportsAppService.billsSummaryCsv(from, to);
	}
}
