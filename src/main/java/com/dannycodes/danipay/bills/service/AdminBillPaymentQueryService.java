package com.dannycodes.danipay.bills.service;

import static com.dannycodes.danipay.common.csv.Csv.q;
import static com.dannycodes.danipay.common.csv.Csv.v;

import com.dannycodes.danipay.bills.dto.AdminBillPaymentResponse;
import com.dannycodes.danipay.bills.entity.BillPayment;
import com.dannycodes.danipay.bills.entity.BillPaymentStatus;
import com.dannycodes.danipay.bills.entity.BillType;
import com.dannycodes.danipay.bills.entity.PayerType;
import com.dannycodes.danipay.bills.repository.BillPaymentRepository;
import com.dannycodes.danipay.transaction.entity.Transaction;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

@Service
@RequiredArgsConstructor
public class AdminBillPaymentQueryService {

	private final BillPaymentRepository billPaymentRepository;

	@Transactional(readOnly = true)
	public Page<AdminBillPaymentResponse> search(String reference, Long walletId, BillType billType, BillPaymentStatus status, String provider,
		PayerType payerType, Long performedByUserId, Instant from, Instant to, int page, int size) {
		Specification<BillPayment> spec = spec(reference, walletId, billType, status, provider, payerType, performedByUserId, from, to);
		PageRequest pr = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
		return billPaymentRepository.findAll(spec, pr).map(this::toResponse);
	}

	public StreamingResponseBody exportCsv(String reference, Long walletId, BillType billType, BillPaymentStatus status, String provider,
		PayerType payerType, Long performedByUserId, Instant from, Instant to, int chunkSize) {
		int safeChunk = Math.max(1, Math.min(chunkSize, 10_000));
		Specification<BillPayment> spec = spec(reference, walletId, billType, status, provider, payerType, performedByUserId, from, to);
		return outputStream -> {
			OutputStreamWriter writer = new OutputStreamWriter(outputStream, StandardCharsets.UTF_8);
			writer.write("id,reference,billType,provider,payerType,performedByUserId,phoneNumber,network,serviceId,variationCode,customerId,amount,cashCollectedAmount,cashCollectedCurrency,status,providerReference,createdAt\n");
			int page = 0;
			while (true) {
				PageRequest pr = PageRequest.of(page, safeChunk, Sort.by(Sort.Direction.DESC, "createdAt"));
				Page<BillPayment> p = billPaymentRepository.findAll(spec, pr);
				for (BillPayment b : p.getContent()) {
					writer.write(csvLine(b));
				}
				writer.flush();
				if (!p.hasNext()) {
					break;
				}
				page++;
			}
		};
	}

	private Specification<BillPayment> spec(String reference, Long walletId, BillType billType, BillPaymentStatus status, String provider,
		PayerType payerType, Long performedByUserId, Instant from, Instant to) {
		return (root, query, cb) -> {
			query.distinct(true);
			if (query.getResultType() != Long.class && query.getResultType() != long.class) {
				root.fetch("transaction");
			}
			Join<BillPayment, Transaction> tx = root.join("transaction");
			List<Predicate> predicates = new ArrayList<>();
			if (reference != null && !reference.isBlank()) {
				predicates.add(cb.equal(tx.get("reference"), reference.trim()));
			}
			if (walletId != null) {
				predicates.add(cb.equal(tx.get("fromWalletId"), walletId));
			}
			if (billType != null) {
				predicates.add(cb.equal(root.get("billType"), billType));
			}
			if (status != null) {
				predicates.add(cb.equal(root.get("status"), status));
			}
			if (provider != null && !provider.isBlank()) {
				predicates.add(cb.equal(cb.lower(root.get("provider")), provider.trim().toLowerCase()));
			}
			if (payerType != null) {
				predicates.add(cb.equal(root.get("payerType"), payerType));
			}
			if (performedByUserId != null) {
				predicates.add(cb.equal(root.get("performedByUserId"), performedByUserId));
			}
			if (from != null) {
				predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), from));
			}
			if (to != null) {
				predicates.add(cb.lessThan(root.get("createdAt"), to));
			}
			return cb.and(predicates.toArray(Predicate[]::new));
		};
	}

	private AdminBillPaymentResponse toResponse(BillPayment payment) {
		return AdminBillPaymentResponse.builder()
			.id(payment.getId())
			.reference(payment.getTransaction().getReference())
			.billType(payment.getBillType().name())
			.provider(payment.getProvider())
			.payerType(payment.getPayerType().name())
			.performedByUserId(payment.getPerformedByUserId())
			.phoneNumber(payment.getPhoneNumber())
			.network(payment.getNetwork())
			.serviceId(payment.getServiceId())
			.variationCode(payment.getVariationCode())
			.customerId(payment.getCustomerId())
			.amount(payment.getAmount())
			.cashCollectedAmount(payment.getCashCollectedAmount())
			.cashCollectedCurrency(payment.getCashCollectedCurrency())
			.status(payment.getStatus().name())
			.providerReference(payment.getProviderReference())
			.createdAt(payment.getCreatedAt())
			.updatedAt(payment.getUpdatedAt())
			.createdBy(payment.getCreatedBy())
			.updatedBy(payment.getUpdatedBy())
			.build();
	}

	private String csvLine(BillPayment b) {
		String ref = b.getTransaction() == null ? null : b.getTransaction().getReference();
		return b.getId() + ","
			+ q(ref) + ","
			+ q(b.getBillType() == null ? null : b.getBillType().name()) + ","
			+ q(b.getProvider()) + ","
			+ q(b.getPayerType() == null ? null : b.getPayerType().name()) + ","
			+ v(b.getPerformedByUserId()) + ","
			+ q(b.getPhoneNumber()) + ","
			+ q(b.getNetwork()) + ","
			+ q(b.getServiceId()) + ","
			+ q(b.getVariationCode()) + ","
			+ q(b.getCustomerId()) + ","
			+ v(b.getAmount()) + ","
			+ v(b.getCashCollectedAmount()) + ","
			+ q(b.getCashCollectedCurrency()) + ","
			+ q(b.getStatus() == null ? null : b.getStatus().name()) + ","
			+ q(b.getProviderReference()) + ","
			+ v(b.getCreatedAt())
			+ "\n";
	}
}

