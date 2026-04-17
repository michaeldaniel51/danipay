package com.dannycodes.danipay.transaction.repository;

import com.dannycodes.danipay.transaction.entity.Transaction;
import com.dannycodes.danipay.transaction.entity.TransactionStatus;
import com.dannycodes.danipay.transaction.entity.TransactionType;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TransactionRepository extends JpaRepository<Transaction, Long>, JpaSpecificationExecutor<Transaction> {
	Optional<Transaction> findByReference(String reference);

	@Query("""
		select t from Transaction t
		where t.fromWalletId = :walletId or t.toWalletId = :walletId
	""")
	Page<Transaction> findAllForWallet(@Param("walletId") Long walletId, Pageable pageable);

	@Query("""
		select coalesce(sum(t.amount), 0)
		from Transaction t
		where t.status = :status
		  and t.type in :types
		  and t.toWalletId = :walletId
		  and t.createdAt >= :from
		  and t.createdAt < :to
	""")
	BigDecimal sumInflow(@Param("walletId") Long walletId, @Param("status") TransactionStatus status,
		@Param("types") java.util.List<TransactionType> types, @Param("from") Instant from, @Param("to") Instant to);

	@Query("""
		select coalesce(sum(t.amount), 0)
		from Transaction t
		where t.status = :status
		  and t.type in :types
		  and t.fromWalletId = :walletId
		  and t.createdAt >= :from
		  and t.createdAt < :to
	""")
	BigDecimal sumOutflow(@Param("walletId") Long walletId, @Param("status") TransactionStatus status,
		@Param("types") java.util.List<TransactionType> types, @Param("from") Instant from, @Param("to") Instant to);
}
