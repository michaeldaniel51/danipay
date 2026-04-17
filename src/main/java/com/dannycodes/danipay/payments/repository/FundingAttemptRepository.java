package com.dannycodes.danipay.payments.repository;

import com.dannycodes.danipay.payments.entity.FundingAttempt;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FundingAttemptRepository extends JpaRepository<FundingAttempt, Long> {
	Optional<FundingAttempt> findByReference(String reference);
}

