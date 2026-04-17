package com.dannycodes.danipay.bills.service;

import com.dannycodes.danipay.audit.service.AuditService;
import com.dannycodes.danipay.bills.dto.BillPaymentResponse;
import com.dannycodes.danipay.bills.entity.BillPayment;
import com.dannycodes.danipay.bills.repository.BillPaymentRepository;
import com.dannycodes.danipay.common.web.NotFoundException;
import com.dannycodes.danipay.security.CurrentUser;
import com.dannycodes.danipay.transaction.entity.Transaction;
import com.dannycodes.danipay.wallet.service.WalletEngineService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BillPaymentsAppService {

	private final BillPaymentRepository billPaymentRepository;
	private final WalletEngineService walletEngineService;
	private final AuditService auditService;

	public Page<BillPaymentResponse> list(Long walletId, int page, int size, HttpServletRequest httpRequest) {
		if (size < 1 || size > 200) {
			throw new IllegalArgumentException("size must be between 1 and 200");
		}
		Long userId = CurrentUser.id();
		walletEngineService.getWalletForUser(userId, walletId);
		PageRequest pr = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
		Page<BillPaymentResponse> res = billPaymentRepository.findAllForWallet(walletId, pr).map(this::toResponse);
		auditService.log(userId, "BILL_PAYMENTS_LIST", "Wallet", String.valueOf(walletId), httpRequest, Map.of(
			"page", page,
			"size", size,
			"count", res.getNumberOfElements()
		));
		return res;
	}

	public BillPaymentResponse get(String reference, HttpServletRequest httpRequest) {
		Long userId = CurrentUser.id();
		Transaction tx = walletEngineService.getByReferenceForUser(userId, reference);
		BillPayment payment = billPaymentRepository.findByTransactionReference(reference)
			.orElseThrow(() -> new NotFoundException("BillPayment not found for reference: " + reference));
		if (tx.getId() == null || payment.getTransaction() == null || !tx.getId().equals(payment.getTransaction().getId())) {
			throw new NotFoundException("BillPayment not found for reference: " + reference);
		}
		auditService.log(userId, "BILL_PAYMENT_VIEW", "BillPayment", String.valueOf(payment.getId()), httpRequest, Map.of());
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

