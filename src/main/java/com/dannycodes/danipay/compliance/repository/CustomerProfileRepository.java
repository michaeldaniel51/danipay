package com.dannycodes.danipay.compliance.repository;

import com.dannycodes.danipay.compliance.entity.CustomerProfile;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerProfileRepository extends JpaRepository<CustomerProfile, Long> {
	Optional<CustomerProfile> findBySubjectId(Long subjectId);
}
