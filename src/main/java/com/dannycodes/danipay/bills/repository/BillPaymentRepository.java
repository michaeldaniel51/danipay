package com.dannycodes.danipay.bills.repository;

import com.dannycodes.danipay.bills.entity.BillPayment;
import com.dannycodes.danipay.bills.entity.BillPaymentStatus;
import com.dannycodes.danipay.bills.entity.BillType;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BillPaymentRepository extends JpaRepository<BillPayment, Long>, JpaSpecificationExecutor<BillPayment> {

	@Query("select bp from BillPayment bp join fetch bp.transaction t where t.reference = :reference")
	Optional<BillPayment> findByTransactionReference(@Param("reference") String reference);

	@Query("""
		select bp from BillPayment bp
		join fetch bp.transaction t
		where t.fromWalletId = :walletId
	""")
	Page<BillPayment> findAllForWallet(@Param("walletId") Long walletId, Pageable pageable);

	@Query("""
		select count(bp) from BillPayment bp
		where bp.performedByUserId = :performedByUserId
		  and (:from is null or bp.createdAt >= :from)
		  and (:to is null or bp.createdAt < :to)
	""")
	long countByPerformer(@Param("performedByUserId") Long performedByUserId, @Param("from") Instant from, @Param("to") Instant to);

	@Query("""
		select count(bp) from BillPayment bp
		where bp.status = :status
		  and (:from is null or bp.createdAt >= :from)
		  and (:to is null or bp.createdAt < :to)
	""")
	long countAllByStatus(@Param("status") BillPaymentStatus status, @Param("from") Instant from, @Param("to") Instant to);

	@Query("""
		select count(bp) from BillPayment bp
		where bp.performedByUserId = :performedByUserId
		  and bp.status = :status
		  and (:from is null or bp.createdAt >= :from)
		  and (:to is null or bp.createdAt < :to)
	""")
	long countByPerformerAndStatus(@Param("performedByUserId") Long performedByUserId, @Param("status") BillPaymentStatus status,
		@Param("from") Instant from, @Param("to") Instant to);

	@Query("""
		select coalesce(sum(bp.amount), 0) from BillPayment bp
		where bp.performedByUserId = :performedByUserId
		  and (:from is null or bp.createdAt >= :from)
		  and (:to is null or bp.createdAt < :to)
	""")
	BigDecimal sumAmountByPerformer(@Param("performedByUserId") Long performedByUserId, @Param("from") Instant from, @Param("to") Instant to);

	@Query("""
		select coalesce(sum(bp.cashCollectedAmount), 0) from BillPayment bp
		where bp.performedByUserId = :performedByUserId
		  and (:from is null or bp.createdAt >= :from)
		  and (:to is null or bp.createdAt < :to)
	""")
	BigDecimal sumCashCollectedByPerformer(@Param("performedByUserId") Long performedByUserId, @Param("from") Instant from,
		@Param("to") Instant to);

	@Query("""
		select coalesce(sum(bp.cashCollectedAmount), 0) from BillPayment bp
		where (:from is null or bp.createdAt >= :from)
		  and (:to is null or bp.createdAt < :to)
	""")
	BigDecimal sumCashCollectedAll(@Param("from") Instant from, @Param("to") Instant to);

	interface PerformerSummaryRow {
		Long getPerformedByUserId();
		Long getCount();
		BigDecimal getTotalAmount();
		BigDecimal getTotalCashCollected();
	}

	@Query("""
		select bp.performedByUserId as performedByUserId,
		       count(bp) as count,
		       coalesce(sum(bp.amount), 0) as totalAmount,
		       coalesce(sum(bp.cashCollectedAmount), 0) as totalCashCollected
		from BillPayment bp
		where bp.performedByUserId in :performedByUserIds
		  and (:from is null or bp.createdAt >= :from)
		  and (:to is null or bp.createdAt < :to)
		group by bp.performedByUserId
	""")
	List<PerformerSummaryRow> summarizeByPerformers(@Param("performedByUserIds") List<Long> performedByUserIds, @Param("from") Instant from,
		@Param("to") Instant to);

	interface BillTypeSummaryRow {
		BillType getBillType();
		Long getCount();
		BigDecimal getTotalAmount();
	}

	@Query("""
		select bp.billType as billType,
		       count(bp) as count,
		       coalesce(sum(bp.amount), 0) as totalAmount
		from BillPayment bp
		where (:from is null or bp.createdAt >= :from)
		  and (:to is null or bp.createdAt < :to)
		group by bp.billType
	""")
	List<BillTypeSummaryRow> summarizeByBillType(@Param("from") Instant from, @Param("to") Instant to);

	interface PerformerStatusSummaryRow {
		Long getPerformedByUserId();
		BillPaymentStatus getStatus();
		Long getCount();
		BigDecimal getTotalAmount();
		BigDecimal getTotalCashCollected();
	}

	@Query("""
		select bp.performedByUserId as performedByUserId,
		       bp.status as status,
		       count(bp) as count,
		       coalesce(sum(bp.amount), 0) as totalAmount,
		       coalesce(sum(bp.cashCollectedAmount), 0) as totalCashCollected
		from BillPayment bp
		where bp.performedByUserId in :performedByUserIds
		  and (:from is null or bp.createdAt >= :from)
		  and (:to is null or bp.createdAt < :to)
		group by bp.performedByUserId, bp.status
	""")
	List<PerformerStatusSummaryRow> summarizeByPerformersAndStatus(@Param("performedByUserIds") List<Long> performedByUserIds,
		@Param("from") Instant from, @Param("to") Instant to);
}
