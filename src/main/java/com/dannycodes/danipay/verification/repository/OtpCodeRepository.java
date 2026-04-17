package com.dannycodes.danipay.verification.repository;

import com.dannycodes.danipay.verification.entity.OtpChannel;
import com.dannycodes.danipay.verification.entity.OtpCode;
import com.dannycodes.danipay.verification.entity.OtpPurpose;
import com.dannycodes.danipay.verification.entity.OtpStatus;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OtpCodeRepository extends JpaRepository<OtpCode, Long> {

	Optional<OtpCode> findTopByUser_IdAndChannelAndPurposeAndStatusOrderByCreatedAtDesc(
		Long userId,
		OtpChannel channel,
		OtpPurpose purpose,
		OtpStatus status
	);

	@Modifying
	@Query("""
		update OtpCode o
		set o.status = com.dannycodes.danipay.verification.entity.OtpStatus.EXPIRED
		where o.user.id = :userId
		  and o.channel = :channel
		  and o.purpose = :purpose
		  and o.status = com.dannycodes.danipay.verification.entity.OtpStatus.ACTIVE
	""")
	int expireActiveForChannelAndPurpose(@Param("userId") Long userId, @Param("channel") OtpChannel channel,
		@Param("purpose") OtpPurpose purpose);

	@Modifying
	@Query("""
		update OtpCode o
		set o.status = com.dannycodes.danipay.verification.entity.OtpStatus.EXPIRED
		where o.status = com.dannycodes.danipay.verification.entity.OtpStatus.ACTIVE
		  and o.expiresAt < :now
	""")
	int expireOld(@Param("now") Instant now);
}
