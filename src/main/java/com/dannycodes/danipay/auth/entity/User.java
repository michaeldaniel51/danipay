package com.dannycodes.danipay.auth.entity;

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
@Table(name = "users", uniqueConstraints = {
	@UniqueConstraint(name = "uq_user_email", columnNames = {"email"}),
	@UniqueConstraint(name = "uq_user_phone", columnNames = {"phoneNumber"})
})
public class User extends AuditedEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 120)
	private String email;

	@Column(nullable = false, length = 20)
	private String phoneNumber;

	@Column(length = 60)
	private String firstName;

	@Column(length = 60)
	private String lastName;

	@Column(length = 60)
	private String middleName;

	@Column(nullable = false, length = 300)
	private String passwordHash;

	@Column(nullable = false, length = 60)
	private String passwordSalt;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private UserStatus status;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private UserRole role;

	@Column(nullable = false)
	private boolean emailVerified;

	@Column(nullable = false)
	private boolean phoneVerified;

	@Builder.Default
	@Column(nullable = false, columnDefinition = "boolean default false")
	private boolean superUser = false;

	private Instant emailVerifiedAt;

	private Instant phoneVerifiedAt;
}
