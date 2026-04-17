package com.dannycodes.danipay.agents.controller;

import com.dannycodes.danipay.reports.dto.BillsSummaryResponse;
import com.dannycodes.danipay.reports.dto.TeamBillsSummaryResponse;
import com.dannycodes.danipay.agents.service.AgentReportsAppService;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/agent/reports")
@RequiredArgsConstructor
@PreAuthorize("hasRole('AGENT')")
public class AgentReportsController {

	private final AgentReportsAppService agentReportsAppService;

	@GetMapping("/summary")
	public BillsSummaryResponse mySummary(@RequestParam(required = false) Instant from, @RequestParam(required = false) Instant to) {
		return agentReportsAppService.mySummary(from, to);
	}

	@GetMapping(value = "/summary.csv", produces = "text/csv")
	public ResponseEntity<byte[]> mySummaryCsv(@RequestParam(required = false) Instant from, @RequestParam(required = false) Instant to) {
		return agentReportsAppService.mySummaryCsv(from, to);
	}

	@GetMapping("/team")
	public TeamBillsSummaryResponse myTeamSummary(@RequestParam(required = false) Instant from, @RequestParam(required = false) Instant to) {
		return agentReportsAppService.myTeamSummary(from, to);
	}

	@GetMapping(value = "/team.csv", produces = "text/csv")
	public ResponseEntity<byte[]> myTeamSummaryCsv(@RequestParam(required = false) Instant from, @RequestParam(required = false) Instant to) {
		return agentReportsAppService.myTeamSummaryCsv(from, to);
	}
}
