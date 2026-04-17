package com.dannycodes.danipay.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtService {

	private final SecretKey key;
	private final long accessTtlMinutes;

	public JwtService(@Value("${danipay.jwt.secretBase64:}") String secretBase64,
		@Value("${danipay.jwt.secret:}") String secret,
		@Value("${danipay.jwt.accessTtlMinutes:15}") long accessTtlMinutes) {
		byte[] bytes;
		if (secretBase64 != null && !secretBase64.isBlank()) {
			bytes = Base64.getDecoder().decode(secretBase64);
		} else if (secret != null && !secret.isBlank()) {
			bytes = secret.getBytes(StandardCharsets.UTF_8);
		} else {
			throw new IllegalArgumentException("JWT secret not configured (danipay.jwt.secretBase64 or danipay.jwt.secret)");
		}
		if (bytes.length < 32) {
			throw new IllegalArgumentException("JWT secret must be at least 32 bytes");
		}
		this.key = Keys.hmacShaKeyFor(bytes);
		this.accessTtlMinutes = accessTtlMinutes;
	}

	public TokenPair issueAccessToken(Long userId, String email, String role) {
		Instant now = Instant.now();
		Instant exp = now.plus(accessTtlMinutes, ChronoUnit.MINUTES);
		String jwt = Jwts.builder()
			.subject(String.valueOf(userId))
			.issuedAt(Date.from(now))
			.expiration(Date.from(exp))
			.claim("email", email)
			.claim("role", role)
			.signWith(key)
			.compact();
		return new TokenPair(jwt, exp);
	}

	public Claims parseAndValidate(String jwt) {
		return Jwts.parser()
			.verifyWith(key)
			.build()
			.parseSignedClaims(jwt)
			.getPayload();
	}

	public Long getUserId(Claims claims) {
		return Long.valueOf(claims.getSubject());
	}

	public record TokenPair(String token, Instant expiresAt) {
	}
}
