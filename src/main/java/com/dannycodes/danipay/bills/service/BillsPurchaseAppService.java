package com.dannycodes.danipay.bills.service;

import com.dannycodes.danipay.audit.service.AuditService;
import com.dannycodes.danipay.bills.dto.AirtimePurchaseRequest;
import com.dannycodes.danipay.bills.dto.BillPaymentResponse;
import com.dannycodes.danipay.bills.dto.DataPurchaseRequest;
import com.dannycodes.danipay.bills.dto.ElectricityPaymentRequest;
import com.dannycodes.danipay.bills.dto.TvPaymentRequest;
import com.dannycodes.danipay.bills.entity.BillPayment;
import com.dannycodes.danipay.bills.entity.PayerType;
import com.dannycodes.danipay.security.CurrentUser;
import com.dannycodes.danipay.verification.VerifiedUserGuard;
import com.dannycodes.danipay.wallet.service.WalletEngineService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BillsPurchaseAppService {

	private final AirtimeService airtimeService;
	private final DataService dataService;
	private final ElectricityService electricityService;
	private final TvService tvService;
	private final AuditService auditService;
	private final VerifiedUserGuard verifiedUserGuard;
	private final WalletEngineService walletEngineService;

	@Transactional
	public BillPaymentResponse airtime(AirtimePurchaseRequest request, HttpServletRequest httpRequest) {
		Long userId = CurrentUser.id();
		verifiedUserGuard.requireVerifiedForMoneyOps();
		Long walletId = walletEngineService.resolveWalletForUser(userId, request.getWalletId()).getId();
		BillPayment payment = airtimeService.purchase(
			userId,
			request.getReference(),
			walletId,
			request.getPhoneNumber(),
			request.getNetwork(),
			request.getAmount(),
			PayerType.WALLET,
			null,
			null
		);
		auditService.log(userId, "BILL_AIRTIME", "BillPayment", String.valueOf(payment.getId()), httpRequest, Map.of(
			"reference", request.getReference(),
			"walletId", walletId,
			"network", request.getNetwork(),
			"amount", request.getAmount().toPlainString()
		));
		return toResponse(payment);
	}

	@Transactional
	public BillPaymentResponse data(DataPurchaseRequest request, HttpServletRequest httpRequest) {
		Long userId = CurrentUser.id();
		verifiedUserGuard.requireVerifiedForMoneyOps();
		Long walletId = walletEngineService.resolveWalletForUser(userId, request.getWalletId()).getId();
		BillPayment payment = dataService.purchase(
			userId,
			request.getReference(),
			walletId,
			request.getPhoneNumber(),
			request.getNetwork(),
			request.getVariationCode(),
			request.getAmount(),
			PayerType.WALLET,
			null,
			null
		);
		auditService.log(userId, "BILL_DATA", "BillPayment", String.valueOf(payment.getId()), httpRequest, Map.of(
			"reference", request.getReference(),
			"walletId", walletId,
			"network", request.getNetwork(),
			"variationCode", request.getVariationCode(),
			"amount", request.getAmount().toPlainString()
		));
		return toResponse(payment);
	}

	@Transactional
	public BillPaymentResponse electricity(ElectricityPaymentRequest request, HttpServletRequest httpRequest) {
		Long userId = CurrentUser.id();
		verifiedUserGuard.requireVerifiedForMoneyOps();
		Long walletId = walletEngineService.resolveWalletForUser(userId, request.getWalletId()).getId();
		BillPayment payment = electricityService.pay(
			userId,
			request.getReference(),
			walletId,
			request.getPhoneNumber(),
			request.getDisco(),
			request.getMeterNumber(),
			request.getMeterType(),
			request.getAmount(),
			PayerType.WALLET,
			null,
			null
		);
		auditService.log(userId, "BILL_ELECTRICITY", "BillPayment", String.valueOf(payment.getId()), httpRequest, Map.of(
			"reference", request.getReference(),
			"walletId", walletId,
			"disco", request.getDisco(),
			"meterType", request.getMeterType(),
			"amount", request.getAmount().toPlainString()
		));
		return toResponse(payment);
	}

	@Transactional
	public BillPaymentResponse tv(TvPaymentRequest request, HttpServletRequest httpRequest) {
		Long userId = CurrentUser.id();
		verifiedUserGuard.requireVerifiedForMoneyOps();
		Long walletId = walletEngineService.resolveWalletForUser(userId, request.getWalletId()).getId();
		BillPayment payment = tvService.pay(
			userId,
			request.getReference(),
			walletId,
			request.getPhoneNumber(),
			request.getService(),
			request.getSmartcardNumber(),
			request.getVariationCode(),
			request.getAmount(),
			PayerType.WALLET,
			null,
			null
		);
		auditService.log(userId, "BILL_TV", "BillPayment", String.valueOf(payment.getId()), httpRequest, Map.of(
			"reference", request.getReference(),
			"walletId", walletId,
			"service", request.getService(),
			"variationCode", request.getVariationCode(),
			"amount", request.getAmount().toPlainString()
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
