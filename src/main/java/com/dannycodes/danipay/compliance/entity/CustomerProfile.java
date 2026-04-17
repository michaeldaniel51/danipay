package com.dannycodes.danipay.compliance.entity;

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
import java.time.Instant;
import java.time.LocalDate;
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
@Table(name = "customer_profiles", uniqueConstraints = {
	@UniqueConstraint(name = "uq_profile_user", columnNames = {"userId"})
})
public class CustomerProfile extends AuditedEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "userId", nullable = false)
	private Long subjectId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private KycTier tier;

	@Column(length = 60)
	private String firstName;

	@Column(length = 60)
	private String lastName;

	@Column(length = 60)
	private String middleName;

	private LocalDate dateOfBirth;

	@Column(length = 220)
	private String addressLine1;

	@Column(length = 120)
	private String city;

	@Column(length = 120)
	private String state;

	@Column(length = 120)
	private String country;

	@Column(length = 40)
	private String postalCode;

	@Enumerated(EnumType.STRING)
	@Column(length = 30)
	private SourceOfFunds sourceOfFunds;

	@Column(nullable = false)
	private boolean pep;

	private Instant termsAcceptedAt;

	private Instant privacyAcceptedAt;
}
