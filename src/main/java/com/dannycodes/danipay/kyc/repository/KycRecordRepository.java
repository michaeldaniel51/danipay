package com.dannycodes.danipay.kyc.repository;

import com.dannycodes.danipay.kyc.entity.KycRecord;
import com.dannycodes.danipay.kyc.entity.KycStatus;
import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface KycRecordRepository extends JpaRepository<KycRecord, Long>, JpaSpecificationExecutor<KycRecord> {
	Optional<KycRecord> findBySubjectId(Long subjectId);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("""
		select kr from KycRecord kr
		where kr.status = :status
		  and (kr.nextVerificationAt is null or kr.nextVerificationAt <= :now)
		order by kr.createdAt asc
	""")
	List<KycRecord> findPendingForVerification(@Param("status") KycStatus status, @Param("now") Instant now, Pageable pageable);
}
