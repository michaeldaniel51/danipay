package com.dannycodes.danipay.auth.repository;

import com.dannycodes.danipay.auth.entity.ClientRefreshToken;
import java.time.Instant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ClientRefreshTokenRepository extends JpaRepository<ClientRefreshToken, String> {

	Optional<ClientRefreshToken> findById(String id);

	@Modifying
	@Query("update ClientRefreshToken rt set rt.revokedAt = :now where rt.clientId = :clientId and rt.revokedAt is null")
	int revokeAllForClient(@Param("clientId") Long clientId, @Param("now") Instant now);
}
