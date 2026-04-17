package com.dannycodes.danipay.wallet.service;

import static com.dannycodes.danipay.common.csv.Csv.q;
import static com.dannycodes.danipay.common.csv.Csv.v;

import com.dannycodes.danipay.wallet.dto.AdminWalletResponse;
import com.dannycodes.danipay.wallet.entity.Wallet;
import com.dannycodes.danipay.wallet.entity.WalletCategory;
import com.dannycodes.danipay.wallet.entity.WalletStatus;
import com.dannycodes.danipay.wallet.repository.WalletRepository;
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
public class AdminWalletQueryService {

	private final WalletRepository walletRepository;

	@Transactional(readOnly = true)
	public Page<AdminWalletResponse> search(Long userId, String currency, WalletCategory category, WalletStatus status, Instant from, Instant to,
		int page, int size) {
		Specification<Wallet> spec = spec(userId, currency, category, status, from, to);
		PageRequest pr = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
		return walletRepository.findAll(spec, pr).map(this::toResponse);
	}

	@Transactional(readOnly = true)
	public Wallet getById(Long walletId) {
		return walletRepository.findById(walletId)
			.orElseThrow(() -> new com.dannycodes.danipay.common.web.NotFoundException("Wallet not found: " + walletId));
	}

	public StreamingResponseBody exportCsv(Long userId, String currency, WalletCategory category, WalletStatus status, Instant from, Instant to,
		int chunkSize) {
		int safeChunk = Math.max(1, Math.min(chunkSize, 10_000));
		Specification<Wallet> spec = spec(userId, currency, category, status, from, to);
		return outputStream -> {
			OutputStreamWriter writer = new OutputStreamWriter(outputStream, StandardCharsets.UTF_8);
			writer.write("id,userId,currency,category,balance,status,fineractAccountId,createdAt,updatedAt,createdBy,updatedBy\n");
			int page = 0;
			while (true) {
				PageRequest pr = PageRequest.of(page, safeChunk, Sort.by(Sort.Direction.DESC, "createdAt"));
				Page<Wallet> p = walletRepository.findAll(spec, pr);
				for (Wallet w : p.getContent()) {
					writer.write(csvLine(w));
				}
				writer.flush();
				if (!p.hasNext()) {
					break;
				}
				page++;
			}
		};
	}

	private Specification<Wallet> spec(Long userId, String currency, WalletCategory category, WalletStatus status, Instant from, Instant to) {
		return (root, q0, cb) -> {
			List<Predicate> predicates = new ArrayList<>();
			if (userId != null) {
				predicates.add(cb.equal(root.get("userId"), userId));
			}
			if (currency != null && !currency.isBlank()) {
				predicates.add(cb.equal(cb.upper(root.get("currency")), currency.trim().toUpperCase()));
			}
			if (category != null) {
				predicates.add(cb.equal(root.get("category"), category));
			}
			if (status != null) {
				predicates.add(cb.equal(root.get("status"), status));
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

	private AdminWalletResponse toResponse(Wallet w) {
		return AdminWalletResponse.builder()
			.id(w.getId())
			.userId(w.getUserId())
			.currency(w.getCurrency())
			.category(w.getCategory().name())
			.balance(w.getBalance())
			.status(w.getStatus().name())
			.fineractAccountId(w.getFineractAccountId())
			.createdAt(w.getCreatedAt())
			.updatedAt(w.getUpdatedAt())
			.createdBy(w.getCreatedBy())
			.updatedBy(w.getUpdatedBy())
			.build();
	}

	private String csvLine(Wallet w) {
		return w.getId() + ","
			+ v(w.getUserId()) + ","
			+ q(w.getCurrency()) + ","
			+ q(w.getCategory() == null ? null : w.getCategory().name()) + ","
			+ v(w.getBalance()) + ","
			+ q(w.getStatus() == null ? null : w.getStatus().name()) + ","
			+ q(w.getFineractAccountId()) + ","
			+ v(w.getCreatedAt()) + ","
			+ v(w.getUpdatedAt()) + ","
			+ v(w.getCreatedBy()) + ","
			+ v(w.getUpdatedBy())
			+ "\n";
	}
}

