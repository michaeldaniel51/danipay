package com.dannycodes.danipay.ledger.repository;

import com.dannycodes.danipay.ledger.entity.LedgerEntry;
import java.math.BigDecimal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, Long> {

	@Query("""
		select coalesce(sum(
			case
				when le.entryType = com.dannycodes.danipay.ledger.entity.LedgerEntryType.CREDIT then le.amount
				else -le.amount
			end
		), 0)
		from LedgerEntry le
		where le.wallet.id = :walletId
	""")
	BigDecimal calculateLedgerBalance(@Param("walletId") Long walletId);
}
