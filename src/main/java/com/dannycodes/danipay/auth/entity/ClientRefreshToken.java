package com.dannycodes.danipay.auth.entity;

import com.dannycodes.danipay.common.entity.AuditedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "client_refresh_tokens")
public class ClientRefreshToken extends AuditedEntity {

	@Id
	@Column(length = 36)
	private String id; // UUID string

	@Column(name = "clientId", nullable = false)
	private Long clientId;

	@Column(nullable = false, length = 300)
	private String secretHash;

	@Column(nullable = false, length = 60)
	private String secretSalt;

	@Column(nullable = false)
	private Instant expiresAt;

	private Instant revokedAt;

	@Column(length = 36)
	private String replacedById;

	@Column(length = 45)
	private String ipAddress;

	@Column(length = 220)
	private String userAgent;
}
