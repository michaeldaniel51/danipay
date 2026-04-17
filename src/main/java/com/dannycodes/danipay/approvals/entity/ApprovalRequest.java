package com.dannycodes.danipay.approvals.entity;

import com.dannycodes.danipay.common.entity.AuditedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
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
@Table(name = "approval_requests")
public class ApprovalRequest extends AuditedEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 40)
	private ApprovalType type;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private ApprovalStatus status;

	@Column(nullable = false)
	private Long makerUserId;

	private Long checkerUserId;

	@Column(nullable = false, length = 4000)
	private String payloadJson;

	@Column(length = 4000)
	private String decisionNote;

	private Instant decidedAt;

	private Instant executedAt;

	@Column(length = 4000)
	private String executionResultJson;

	@Column(length = 4000)
	private String failureReason;
}

