package com.dannycodes.danipay.bills.entity;

import com.dannycodes.danipay.common.entity.AuditedEntity;
import com.dannycodes.danipay.transaction.entity.Transaction;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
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
@Table(name = "bill_payments", uniqueConstraints = {
	@UniqueConstraint(name = "uq_bill_tx", columnNames = {"transactionId"})
})
public class BillPayment extends AuditedEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "transactionId", nullable = false)
	private Transaction transaction;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private BillType billType;

	@Column(nullable = false, length = 30)
	private String provider;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private PayerType payerType;

	private Long performedByUserId;

	@Column(nullable = false, length = 20)
	private String phoneNumber;

	@Column(length = 20)
	private String network;

	@Column(length = 80)
	private String serviceId;

	@Column(length = 80)
	private String variationCode;

	@Column(length = 80)
	private String customerId;

	@Column(nullable = false, precision = 19, scale = 2)
	private BigDecimal amount;

	@Column(precision = 19, scale = 2)
	private BigDecimal cashCollectedAmount;

	@Column(length = 3)
	private String cashCollectedCurrency;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private BillPaymentStatus status;

	@Column(length = 80)
	private String providerReference;
}
