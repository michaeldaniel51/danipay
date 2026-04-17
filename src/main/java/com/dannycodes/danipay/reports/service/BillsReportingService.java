package com.dannycodes.danipay.reports.service;

import com.dannycodes.danipay.bills.entity.BillPaymentStatus;
import com.dannycodes.danipay.bills.repository.BillPaymentRepository;
import com.dannycodes.danipay.reports.dto.BillsSummaryResponse;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BillsReportingService {

	private final BillPaymentRepository billPaymentRepository;

	@Transactional(readOnly = true)
	public BillsSummaryResponse summaryForPerformer(Long userId, Instant from, Instant to) {
		long total = billPaymentRepository.countByPerformer(userId, from, to);
		long success = billPaymentRepository.countByPerformerAndStatus(userId, BillPaymentStatus.SUCCESS, from, to);
		long failed = billPaymentRepository.countByPerformerAndStatus(userId, BillPaymentStatus.FAILED, from, to);
		BigDecimal totalAmount = billPaymentRepository.sumAmountByPerformer(userId, from, to);
		BigDecimal totalCash = billPaymentRepository.sumCashCollectedByPerformer(userId, from, to);
		return BillsSummaryResponse.builder()
			.totalCount(total)
			.successCount(success)
			.failedCount(failed)
			.totalAmount(totalAmount)
			.totalCashCollected(totalCash)
			.build();
	}
}

