package com.dannycodes.danipay.agents.controller;

import com.dannycodes.danipay.agents.dto.AgentAirtimeRequest;
import com.dannycodes.danipay.agents.dto.AgentDataRequest;
import com.dannycodes.danipay.agents.dto.AgentElectricityRequest;
import com.dannycodes.danipay.agents.dto.AgentTvRequest;
import com.dannycodes.danipay.agents.service.AgentBillsAppService;
import com.dannycodes.danipay.bills.dto.BillPaymentResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/agent/bills")
@RequiredArgsConstructor
@PreAuthorize("hasRole('AGENT')")
public class AgentBillsController {

	private final AgentBillsAppService agentBillsAppService;

	@PostMapping("/airtime")
	public BillPaymentResponse airtime(@RequestBody AgentAirtimeRequest request, HttpServletRequest httpRequest) {
		return agentBillsAppService.airtime(request, httpRequest);
	}

	@PostMapping("/data")
	public BillPaymentResponse data(@RequestBody AgentDataRequest request, HttpServletRequest httpRequest) {
		return agentBillsAppService.data(request, httpRequest);
	}

	@PostMapping("/electricity")
	public BillPaymentResponse electricity(@RequestBody AgentElectricityRequest request, HttpServletRequest httpRequest) {
		return agentBillsAppService.electricity(request, httpRequest);
	}

	@PostMapping("/tv")
	public BillPaymentResponse tv(@RequestBody AgentTvRequest request, HttpServletRequest httpRequest) {
		return agentBillsAppService.tv(request, httpRequest);
	}
}
