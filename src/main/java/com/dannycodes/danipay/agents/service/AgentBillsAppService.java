package com.dannycodes.danipay.agents.service;

import com.dannycodes.danipay.agents.dto.AgentAirtimeRequest;
import com.dannycodes.danipay.agents.dto.AgentDataRequest;
import com.dannycodes.danipay.agents.dto.AgentElectricityRequest;
import com.dannycodes.danipay.agents.dto.AgentTvRequest;
import com.dannycodes.danipay.audit.service.AuditService;
import com.dannycodes.danipay.bills.dto.BillPaymentResponse;
import com.dannycodes.danipay.bills.entity.BillPayment;
import com.dannycodes.danipay.bills.entity.PayerType;
import com.dannycodes.danipay.bills.service.AirtimeService;
import com.dannycodes.danipay.bills.service.DataService;
import com.dannycodes.danipay.bills.service.ElectricityService;
import com.dannycodes.danipay.bills.service.TvService;
import com.dannycodes.danipay.security.CurrentUser;
import com.dannycodes.danipay.verification.VerifiedUserGuard;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AgentBillsAppService {

	private final AirtimeService airtimeService;
	private final DataService dataService;
	private final ElectricityService electricityService;
	private final TvService tvService;
	private final AuditService auditService;
	private final VerifiedUserGuard verifiedUserGuard;
	private final AgentWalletGuard agentWalletGuard;

	public BillPaymentResponse airtime(AgentAirtimeRequest request, HttpServletRequest httpRequest) {
		Long agentUserId = CurrentUser.id();
		verifiedUserGuard.requireVerifiedForMoneyOps();
		agentWalletGuard.requireAgentWallet(agentUserId, request.getAgentWalletId());
		BillPayment payment = airtimeService.purchase(
			agentUserId,
			request.getReference(),
			request.getAgentWalletId(),
			request.getCustomerPhoneNumber(),
			request.getNetwork(),
			request.getAmount(),
			PayerType.CASH,
			request.getCashCollectedAmount(),
			"NGN"
		);
		auditService.log(agentUserId, "AGENT_BILL_AIRTIME", "BillPayment", String.valueOf(payment.getId()), httpRequest, Map.of(
			"cashCollectedAmount", request.getCashCollectedAmount() == null ? null : request.getCashCollectedAmount().toPlainString()
		));
		return toResponse(payment);
	}

	public BillPaymentResponse data(AgentDataRequest request, HttpServletRequest httpRequest) {
		Long agentUserId = CurrentUser.id();
		verifiedUserGuard.requireVerifiedForMoneyOps();
		agentWalletGuard.requireAgentWallet(agentUserId, request.getAgentWalletId());
		BillPayment payment = dataService.purchase(
			agentUserId,
			request.getReference(),
			request.getAgentWalletId(),
			request.getCustomerPhoneNumber(),
			request.getNetwork(),
			request.getVariationCode(),
			request.getAmount(),
			PayerType.CASH,
			request.getCashCollectedAmount(),
			"NGN"
		);
		auditService.log(agentUserId, "AGENT_BILL_DATA", "BillPayment", String.valueOf(payment.getId()), httpRequest, Map.of(
			"cashCollectedAmount", request.getCashCollectedAmount() == null ? null : request.getCashCollectedAmount().toPlainString()
		));
		return toResponse(payment);
	}

	public BillPaymentResponse electricity(AgentElectricityRequest request, HttpServletRequest httpRequest) {
		Long agentUserId = CurrentUser.id();
		verifiedUserGuard.requireVerifiedForMoneyOps();
		agentWalletGuard.requireAgentWallet(agentUserId, request.getAgentWalletId());
		BillPayment payment = electricityService.pay(
			agentUserId,
			request.getReference(),
			request.getAgentWalletId(),
			request.getCustomerPhoneNumber(),
			request.getDisco(),
			request.getMeterNumber(),
			request.getMeterType(),
			request.getAmount(),
			PayerType.CASH,
			request.getCashCollectedAmount(),
			"NGN"
		);
		auditService.log(agentUserId, "AGENT_BILL_ELECTRICITY", "BillPayment", String.valueOf(payment.getId()), httpRequest, Map.of(
			"cashCollectedAmount", request.getCashCollectedAmount() == null ? null : request.getCashCollectedAmount().toPlainString()
		));
		return toResponse(payment);
	}

	public BillPaymentResponse tv(AgentTvRequest request, HttpServletRequest httpRequest) {
		Long agentUserId = CurrentUser.id();
		verifiedUserGuard.requireVerifiedForMoneyOps();
		agentWalletGuard.requireAgentWallet(agentUserId, request.getAgentWalletId());
		BillPayment payment = tvService.pay(
			agentUserId,
			request.getReference(),
			request.getAgentWalletId(),
			request.getCustomerPhoneNumber(),
			request.getService(),
			request.getSmartcardNumber(),
			request.getVariationCode(),
			request.getAmount(),
			PayerType.CASH,
			request.getCashCollectedAmount(),
			"NGN"
		);
		auditService.log(agentUserId, "AGENT_BILL_TV", "BillPayment", String.valueOf(payment.getId()), httpRequest, Map.of(
			"cashCollectedAmount", request.getCashCollectedAmount() == null ? null : request.getCashCollectedAmount().toPlainString()
		));
		return toResponse(payment);
	}

	private BillPaymentResponse toResponse(BillPayment payment) {
		return BillPaymentResponse.builder()
			.id(payment.getId())
			.reference(payment.getTransaction().getReference())
			.billType(payment.getBillType().name())
			.provider(payment.getProvider())
			.phoneNumber(payment.getPhoneNumber())
			.network(payment.getNetwork())
			.amount(payment.getAmount())
			.status(payment.getStatus().name())
			.providerReference(payment.getProviderReference())
			.createdAt(payment.getCreatedAt())
			.build();
	}
}

