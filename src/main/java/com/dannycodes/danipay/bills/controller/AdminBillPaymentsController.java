package com.dannycodes.danipay.bills.controller;

import com.dannycodes.danipay.bills.dto.AdminBillPaymentResponse;
import com.dannycodes.danipay.bills.entity.BillPaymentStatus;
import com.dannycodes.danipay.bills.entity.BillType;
import com.dannycodes.danipay.bills.entity.PayerType;
import com.dannycodes.danipay.bills.service.AdminBillPaymentsAppService;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

@RestController
@RequestMapping("/api/admin/bill-payments")
@RequiredArgsConstructor
public class AdminBillPaymentsController {

	private final AdminBillPaymentsAppService adminBillPaymentsAppService;

	@GetMapping
	@PreAuthorize("hasAuthority('PERM_TRANSACTION_VIEW_ANY')")
	public Page<AdminBillPaymentResponse> list(
		@RequestParam(required = false) String reference,
		@RequestParam(required = false) Long walletId,
		@RequestParam(required = false) BillType billType,
		@RequestParam(required = false) BillPaymentStatus status,
		@RequestParam(required = false) String provider,
		@RequestParam(required = false) PayerType payerType,
		@RequestParam(required = false) Long performedByUserId,
		@RequestParam(required = false) Instant from,
		@RequestParam(required = false) Instant to,
		@RequestParam(defaultValue = "0") int page,
		@RequestParam(defaultValue = "50") int size,
		HttpServletRequest httpRequest
	) {
		return adminBillPaymentsAppService.list(reference, walletId, billType, status, provider, payerType, performedByUserId, from, to, page, size,
			httpRequest);
	}

	@GetMapping(value = "/export.csv", produces = "text/csv")
	@PreAuthorize("hasAuthority('PERM_TRANSACTION_VIEW_ANY')")
	public ResponseEntity<StreamingResponseBody> exportCsv(
		@RequestParam(required = false) String reference,
		@RequestParam(required = false) Long walletId,
		@RequestParam(required = false) BillType billType,
		@RequestParam(required = false) BillPaymentStatus status,
		@RequestParam(required = false) String provider,
		@RequestParam(required = false) PayerType payerType,
		@RequestParam(required = false) Long performedByUserId,
		@RequestParam(required = false) Instant from,
		@RequestParam(required = false) Instant to,
		@RequestParam(defaultValue = "1000") int chunkSize,
		HttpServletRequest httpRequest
	) {
		return adminBillPaymentsAppService.exportCsv(reference, walletId, billType, status, provider, payerType, performedByUserId, from, to, chunkSize,
			httpRequest);
	}
}
