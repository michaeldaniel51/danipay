package com.dannycodes.danipay.reports.service;

import com.dannycodes.danipay.bills.entity.BillPaymentStatus;
import com.dannycodes.danipay.bills.repository.BillPaymentRepository;
import com.dannycodes.danipay.reports.dto.AdminBillsReportResponse;
import com.dannycodes.danipay.reports.dto.BillTypeSummaryResponse;
import com.dannycodes.danipay.reports.dto.BillsSummaryResponse;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminReportsService {

	private final BillPaymentRepository billPaymentRepository;

	@Transactional(readOnly = true)
	public AdminBillsReportResponse bills(Instant from, Instant to) {
		var byType = billPaymentRepository.summarizeByBillType(from, to).stream()
			.map(r -> BillTypeSummaryResponse.builder()
				.billType(r.getBillType().name())
				.count(r.getCount())
				.totalAmount(r.getTotalAmount())
				.build())
			.toList();

		long totalCount = byType.stream().mapToLong(BillTypeSummaryResponse::getCount).sum();
		BigDecimal totalAmount = byType.stream().map(BillTypeSummaryResponse::getTotalAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

		long successCount = billPaymentRepository.countAllByStatus(BillPaymentStatus.SUCCESS, from, to);
		long failedCount = billPaymentRepository.countAllByStatus(BillPaymentStatus.FAILED, from, to);
		BigDecimal cashCollected = billPaymentRepository.sumCashCollectedAll(from, to);

		return AdminBillsReportResponse.builder()
			.total(BillsSummaryResponse.builder()
				.totalCount(totalCount)
				.successCount(successCount)
				.failedCount(failedCount)
				.totalAmount(totalAmount)
				.totalCashCollected(cashCollected)
				.build())
			.byBillType(byType)
			.build();
	}
}

