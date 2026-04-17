package com.dannycodes.danipay.auth.service;

import static com.dannycodes.danipay.common.csv.Csv.q;
import static com.dannycodes.danipay.common.csv.Csv.v;

import com.dannycodes.danipay.auth.dto.AdminUserResponse;
import com.dannycodes.danipay.auth.entity.User;
import com.dannycodes.danipay.auth.entity.UserRole;
import com.dannycodes.danipay.auth.entity.UserStatus;
import com.dannycodes.danipay.auth.repository.UserRepository;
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
public class AdminUserQueryService {

	private final UserRepository userRepository;

	@Transactional(readOnly = true)
	public Page<AdminUserResponse> search(String q, UserStatus status, UserRole legacyRole, Boolean emailVerified, Boolean phoneVerified,
		Instant from, Instant to, int page, int size) {
		Specification<User> spec = spec(q, status, legacyRole, emailVerified, phoneVerified, from, to);
		PageRequest pr = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
		return userRepository.findAll(spec, pr).map(this::toResponse);
	}

	@Transactional(readOnly = true)
	public User getById(Long userId) {
		return userRepository.findById(userId).orElseThrow(() -> new com.dannycodes.danipay.common.web.NotFoundException("User not found: " + userId));
	}

	public StreamingResponseBody exportCsv(String q, UserStatus status, UserRole legacyRole, Boolean emailVerified, Boolean phoneVerified,
		Instant from, Instant to, int chunkSize) {
		int safeChunk = Math.max(1, Math.min(chunkSize, 10_000));
		Specification<User> spec = spec(q, status, legacyRole, emailVerified, phoneVerified, from, to);
		return outputStream -> {
			OutputStreamWriter writer = new OutputStreamWriter(outputStream, StandardCharsets.UTF_8);
			writer.write(
				"id,email,phoneNumber,firstName,lastName,middleName,status,legacyRole,superUser,emailVerified,phoneVerified,createdAt,updatedAt,createdBy,updatedBy\n");
			int page = 0;
			while (true) {
				PageRequest pr = PageRequest.of(page, safeChunk, Sort.by(Sort.Direction.DESC, "createdAt"));
				Page<User> p = userRepository.findAll(spec, pr);
				for (User u : p.getContent()) {
					writer.write(csvLine(u));
				}
				writer.flush();
				if (!p.hasNext()) {
					break;
				}
				page++;
			}
		};
	}

	private Specification<User> spec(String query, UserStatus status, UserRole legacyRole, Boolean emailVerified, Boolean phoneVerified,
		Instant from, Instant to) {
		return (root, q0, cb) -> {
			List<Predicate> predicates = new ArrayList<>();
			if (query != null && !query.isBlank()) {
				String like = "%" + query.trim().toLowerCase() + "%";
				Predicate emailLike = cb.like(cb.lower(root.get("email")), like);
				Predicate phoneLike = cb.like(cb.lower(root.get("phoneNumber")), like);
				Predicate firstNameLike = cb.like(cb.lower(root.get("firstName")), like);
				Predicate lastNameLike = cb.like(cb.lower(root.get("lastName")), like);
				Predicate middleNameLike = cb.like(cb.lower(root.get("middleName")), like);
				predicates.add(cb.or(emailLike, phoneLike, firstNameLike, lastNameLike, middleNameLike));
			}
			if (status != null) {
				predicates.add(cb.equal(root.get("status"), status));
			}
			if (legacyRole != null) {
				predicates.add(cb.equal(root.get("role"), legacyRole));
			}
			if (emailVerified != null) {
				predicates.add(cb.equal(root.get("emailVerified"), emailVerified));
			}
			if (phoneVerified != null) {
				predicates.add(cb.equal(root.get("phoneVerified"), phoneVerified));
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

	private AdminUserResponse toResponse(User u) {
		return AdminUserResponse.builder()
			.id(u.getId())
			.email(u.getEmail())
			.phoneNumber(u.getPhoneNumber())
			.firstName(u.getFirstName())
			.lastName(u.getLastName())
			.middleName(u.getMiddleName())
			.status(u.getStatus().name())
			.legacyRole(u.getRole().name())
			.superUser(u.isSuperUser())
			.roles(List.of())
			.emailVerified(u.isEmailVerified())
			.phoneVerified(u.isPhoneVerified())
			.createdAt(u.getCreatedAt())
			.updatedAt(u.getUpdatedAt())
			.createdBy(u.getCreatedBy())
			.updatedBy(u.getUpdatedBy())
			.build();
	}

	private String csvLine(User u) {
		return u.getId() + ","
			+ q(u.getEmail()) + ","
			+ q(u.getPhoneNumber()) + ","
			+ q(u.getFirstName()) + ","
			+ q(u.getLastName()) + ","
			+ q(u.getMiddleName()) + ","
			+ q(u.getStatus() == null ? null : u.getStatus().name()) + ","
			+ q(u.getRole() == null ? null : u.getRole().name()) + ","
			+ v(u.isSuperUser()) + ","
			+ v(u.isEmailVerified()) + ","
			+ v(u.isPhoneVerified()) + ","
			+ v(u.getCreatedAt()) + ","
			+ v(u.getUpdatedAt()) + ","
			+ v(u.getCreatedBy()) + ","
			+ v(u.getUpdatedBy())
			+ "\n";
	}
}
