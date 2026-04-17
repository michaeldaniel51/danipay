package com.dannycodes.danipay.kyc.entity;

import com.dannycodes.danipay.common.entity.AuditedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDate;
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
@Table(name = "kyc_records", uniqueConstraints = {
	@UniqueConstraint(name = "uq_kyc_user", columnNames = {"userId"})
})
public class KycRecord extends AuditedEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "userId", nullable = false)
	private Long subjectId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private KycStatus status;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private KycMethod method;

	@Column(length = 120)
	private String fullName;

	private LocalDate dateOfBirth;

	@Column(length = 220)
	private String address;

	@Column(length = 2000)
	private String bvnEncrypted;

	@Column(length = 2000)
	private String ninEncrypted;

	@Column(length = 2000)
	private String passportNumberEncrypted;

	@Column(length = 260)
	private String passportImageUrl;

	@Column(length = 4)
	private String bvnLast4;

	@Column(length = 4)
	private String ninLast4;

	@Column(length = 4)
	private String passportLast4;

	@Column(nullable = false)
	private int verificationAttempts;

	private Instant nextVerificationAt;

	private Instant lastVerificationAt;

	@Column(length = 300)
	private String lastVerificationError;
}
