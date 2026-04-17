package com.dannycodes.danipay.verification.repository;

import com.dannycodes.danipay.verification.entity.ClientOtpCode;
import com.dannycodes.danipay.verification.entity.OtpChannel;
import com.dannycodes.danipay.verification.entity.OtpPurpose;
import com.dannycodes.danipay.verification.entity.OtpStatus;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ClientOtpCodeRepository extends JpaRepository<ClientOtpCode, Long> {

	Optional<ClientOtpCode> findTopByClientIdAndChannelAndPurposeAndStatusOrderByCreatedAtDesc(
		Long clientId,
		OtpChannel channel,
		OtpPurpose purpose,
		OtpStatus status
	);

	@Modifying
	@Query("""
		update ClientOtpCode o
		set o.status = com.dannycodes.danipay.verification.entity.OtpStatus.EXPIRED
		where o.clientId = :clientId
		  and o.channel = :channel
		  and o.purpose = :purpose
		  and o.status = com.dannycodes.danipay.verification.entity.OtpStatus.ACTIVE
	""")
	int expireActiveForChannelAndPurpose(@Param("clientId") Long clientId, @Param("channel") OtpChannel channel,
		@Param("purpose") OtpPurpose purpose);

	@Modifying
	@Query("""
		update ClientOtpCode o
		set o.status = com.dannycodes.danipay.verification.entity.OtpStatus.EXPIRED
		where o.status = com.dannycodes.danipay.verification.entity.OtpStatus.ACTIVE
		  and o.expiresAt < :now
	""")
	int expireOld(@Param("now") Instant now);
}
