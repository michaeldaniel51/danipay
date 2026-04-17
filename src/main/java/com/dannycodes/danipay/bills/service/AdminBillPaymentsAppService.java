package com.dannycodes.danipay.bills.service;

import com.dannycodes.danipay.audit.service.AuditService;
import com.dannycodes.danipay.bills.dto.AdminBillPaymentResponse;
import com.dannycodes.danipay.bills.entity.BillPaymentStatus;
import com.dannycodes.danipay.bills.entity.BillType;
import com.dannycodes.danipay.bills.entity.PayerType;
import com.dannycodes.danipay.common.web.StreamingCsvResponse;
import com.dannycodes.danipay.security.CurrentUser;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

@Service
@RequiredArgsConstructor
public class AdminBillPaymentsAppService {

	private final AuditService auditService;
	private final AdminBillPaymentQueryService adminBillPaymentQueryService;

	public Page<AdminBillPaymentResponse> list(
		String reference,
		Long walletId,
		BillType billType,
		BillPaymentStatus status,
		String provider,
		PayerType payerType,
		Long performedByUserId,
		Instant from,
		Instant to,
		int page,
		int size,
		HttpServletRequest httpRequest
	) {
		if (size < 1 || size > 200) {
			throw new IllegalArgumentException("size must be between 1 and 200");
		}
		Page<AdminBillPaymentResponse> res = adminBillPaymentQueryService.search(reference, walletId, billType, status, provider, payerType,
			performedByUserId, from, to, page, size);

		Long adminUserId = CurrentUser.id();
		auditService.log(adminUserId, "ADMIN_BILL_PAYMENTS_LIST", "BillPayment", null, httpRequest, Map.of(
			"page", page,
			"size", size,
			"count", res.getNumberOfElements()
		));
		return res;
	}

	public ResponseEntity<StreamingResponseBody> exportCsv(
		String reference,
		Long walletId,
		BillType billType,
		BillPaymentStatus status,
		String provider,
		PayerType payerType,
		Long performedByUserId,
		Instant from,
		Instant to,
		int chunkSize,
		HttpServletRequest httpRequest
	) {
		StreamingResponseBody body = adminBillPaymentQueryService.exportCsv(reference, walletId, billType, status, provider, payerType,
			performedByUserId, from, to, chunkSize);
		Long adminUserId = CurrentUser.id();
		auditService.log(adminUserId, "ADMIN_BILL_PAYMENTS_EXPORT_CSV", "BillPayment", null, httpRequest, Map.of());
		return StreamingCsvResponse.download("bill-payments.csv", body);
	}
}

