package com.dannycodes.danipay.common.entity;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import java.time.Instant;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import lombok.Getter;

@Getter
@MappedSuperclass
public abstract class AuditedEntity {

	@Column(nullable = false, updatable = false)
	private Instant createdAt;

	@Column(nullable = false)
	private Instant updatedAt;

	@Column(updatable = false)
	private Long createdBy;

	private Long updatedBy;

	@PrePersist
	void prePersist() {
		Instant now = Instant.now();
		this.createdAt = now;
		this.updatedAt = now;
		Long actor = currentActorIdOrNull();
		if (this.createdBy == null) {
			this.createdBy = actor;
		}
		this.updatedBy = actor;
	}

	@PreUpdate
	void preUpdate() {
		this.updatedAt = Instant.now();
		this.updatedBy = currentActorIdOrNull();
	}

	private Long currentActorIdOrNull() {
		try {
			Authentication auth = SecurityContextHolder.getContext().getAuthentication();
			if (auth == null || auth.getPrincipal() == null) {
				return null;
			}
			Object principal = auth.getPrincipal();
			if (principal instanceof Long id) {
				return id;
			}
			if (principal instanceof String s) {
				return Long.valueOf(s);
			}
			return null;
		} catch (Exception ignored) {
			return null;
		}
	}
}
