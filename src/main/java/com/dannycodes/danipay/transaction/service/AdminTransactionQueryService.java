package com.dannycodes.danipay.transaction.service;

import static com.dannycodes.danipay.common.csv.Csv.q;
import static com.dannycodes.danipay.common.csv.Csv.v;

import com.dannycodes.danipay.transaction.dto.TransactionResponse;
import com.dannycodes.danipay.transaction.entity.Transaction;
import com.dannycodes.danipay.transaction.entity.TransactionStatus;
import com.dannycodes.danipay.transaction.entity.TransactionType;
import com.dannycodes.danipay.transaction.repository.TransactionRepository;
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
public class AdminTransactionQueryService {

	private final TransactionRepository transactionRepository;

	@Transactional(readOnly = true)
	public Page<TransactionResponse> search(String reference, TransactionType type, TransactionStatus status, String currency, Long walletId,
		Long fromWalletId, Long toWalletId, Instant from, Instant to, int page, int size) {
		Specification<Transaction> spec = spec(reference, type, status, currency, walletId, fromWalletId, toWalletId, from, to);
		PageRequest pr = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
		return transactionRepository.findAll(spec, pr).map(this::toResponse);
	}

	public StreamingResponseBody exportCsv(String reference, TransactionType type, TransactionStatus status, String currency, Long walletId,
		Long fromWalletId, Long toWalletId, Instant from, Instant to, int chunkSize) {
		int safeChunk = Math.max(1, Math.min(chunkSize, 10_000));
		Specification<Transaction> spec = spec(reference, type, status, currency, walletId, fromWalletId, toWalletId, from, to);
		return outputStream -> {
			OutputStreamWriter writer = new OutputStreamWriter(outputStream, StandardCharsets.UTF_8);
			writer.write("id,reference,type,status,amount,currency,fromWalletId,toWalletId,narration,createdAt\n");
			int page = 0;
			while (true) {
				PageRequest pr = PageRequest.of(page, safeChunk, Sort.by(Sort.Direction.DESC, "createdAt"));
				Page<Transaction> p = transactionRepository.findAll(spec, pr);
				for (Transaction tx : p.getContent()) {
					writer.write(csvLine(tx));
				}
				writer.flush();
				if (!p.hasNext()) {
					break;
				}
				page++;
			}
		};
	}

	private Specification<Transaction> spec(String reference, TransactionType type, TransactionStatus status, String currency, Long walletId,
		Long fromWalletId, Long toWalletId, Instant from, Instant to) {
		return (root, q0, cb) -> {
			List<Predicate> predicates = new ArrayList<>();
			if (reference != null && !reference.isBlank()) {
				predicates.add(cb.equal(root.get("reference"), reference.trim()));
			}
			if (type != null) {
				predicates.add(cb.equal(root.get("type"), type));
			}
			if (status != null) {
				predicates.add(cb.equal(root.get("status"), status));
			}
			if (currency != null && !currency.isBlank()) {
				predicates.add(cb.equal(cb.upper(root.get("currency")), currency.trim().toUpperCase()));
			}
			if (walletId != null) {
				predicates.add(cb.or(cb.equal(root.get("fromWalletId"), walletId), cb.equal(root.get("toWalletId"), walletId)));
			}
			if (fromWalletId != null) {
				predicates.add(cb.equal(root.get("fromWalletId"), fromWalletId));
			}
			if (toWalletId != null) {
				predicates.add(cb.equal(root.get("toWalletId"), toWalletId));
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

	private TransactionResponse toResponse(Transaction tx) {
		return TransactionResponse.builder()
			.id(tx.getId())
			.reference(tx.getReference())
			.type(tx.getType().name())
			.status(tx.getStatus().name())
			.amount(tx.getAmount())
			.currency(tx.getCurrency())
			.fromWalletId(tx.getFromWalletId())
			.toWalletId(tx.getToWalletId())
			.narration(tx.getNarration())
			.createdAt(tx.getCreatedAt())
			.build();
	}

	private String csvLine(Transaction tx) {
		return tx.getId() + ","
			+ q(tx.getReference()) + ","
			+ q(tx.getType() == null ? null : tx.getType().name()) + ","
			+ q(tx.getStatus() == null ? null : tx.getStatus().name()) + ","
			+ v(tx.getAmount()) + ","
			+ q(tx.getCurrency()) + ","
			+ v(tx.getFromWalletId()) + ","
			+ v(tx.getToWalletId()) + ","
			+ q(tx.getNarration()) + ","
			+ v(tx.getCreatedAt())
			+ "\n";
	}
}

