package com.dannycodes.danipay.verification.entity;

import com.dannycodes.danipay.auth.entity.User;
import com.dannycodes.danipay.common.entity.AuditedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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
@Table(name = "otp_codes")
public class OtpCode extends AuditedEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "userId", nullable = false)
	private User user;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private OtpChannel channel;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private OtpPurpose purpose;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private OtpStatus status;

	@Column(nullable = false, length = 120)
	private String codeHash;

	@Column(nullable = false, length = 40)
	private String codeSalt;

	@Column(nullable = false)
	private Instant expiresAt;

	@Column(nullable = false)
	private int attempts;

	private Instant usedAt;
}

