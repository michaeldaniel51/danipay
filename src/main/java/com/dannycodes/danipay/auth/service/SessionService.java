package com.dannycodes.danipay.auth.service;

import com.dannycodes.danipay.auth.entity.Client;
import com.dannycodes.danipay.auth.entity.ClientRefreshToken;
import com.dannycodes.danipay.auth.entity.ClientStatus;
import com.dannycodes.danipay.auth.entity.RefreshToken;
import com.dannycodes.danipay.auth.entity.User;
import com.dannycodes.danipay.auth.entity.UserStatus;
import com.dannycodes.danipay.auth.repository.ClientRefreshTokenRepository;
import com.dannycodes.danipay.auth.repository.ClientRepository;
import com.dannycodes.danipay.auth.repository.RefreshTokenRepository;
import com.dannycodes.danipay.common.web.UnauthorizedException;
import com.dannycodes.danipay.security.ActorIds;
import com.dannycodes.danipay.security.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SessionService {

	private static final SecureRandom RANDOM = new SecureRandom();

	private final RefreshTokenRepository refreshTokenRepository;
	private final ClientRefreshTokenRepository clientRefreshTokenRepository;
	private final ClientRepository clientRepository;
	private final PasswordHasher passwordHasher;
	private final JwtService jwtService;

	@Value("${danipay.jwt.refreshTtlDays:30}")
	private long refreshTtlDays;

	@Transactional
	public SessionTokens createSession(User user, HttpServletRequest request) {
		JwtService.TokenPair access = jwtService.issueAccessToken(user.getId(), user.getEmail(), user.getRole().name());
		RefreshTokenIssued refresh = issueRefreshToken(user, request);
		return new SessionTokens(access.token(), access.expiresAt(), refresh.token, refresh.expiresAt);
	}

	@Transactional
	public SessionTokens createSession(Client client, HttpServletRequest request) {
		Long subjectId = ActorIds.toClientSubjectId(client.getId());
		JwtService.TokenPair access = jwtService.issueAccessToken(subjectId, client.getEmail(), "CUSTOMER");
		RefreshTokenIssued refresh = issueRefreshToken(client, request);
		return new SessionTokens(access.token(), access.expiresAt(), refresh.token, refresh.expiresAt);
	}

	@Transactional
	public SessionTokens refresh(String refreshToken, HttpServletRequest request) {
		ParsedRefresh parsed = parse(refreshToken);
		RefreshToken storedUserToken = refreshTokenRepository.findById(parsed.id).orElse(null);
		if (storedUserToken != null) {
			return refreshForUser(storedUserToken, parsed.secret, request);
		}

		ClientRefreshToken storedClientToken = clientRefreshTokenRepository.findById(parsed.id)
			.orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));
		return refreshForClient(storedClientToken, parsed.secret, request);
	}

	@Transactional
	public void logoutAll(Long subjectId) {
		if (ActorIds.isClientSubjectId(subjectId)) {
			clientRefreshTokenRepository.revokeAllForClient(ActorIds.toClientId(subjectId), Instant.now());
			return;
		}
		refreshTokenRepository.revokeAllForUser(subjectId, Instant.now());
	}

	private SessionTokens refreshForUser(RefreshToken stored, String secret, HttpServletRequest request) {
		if (stored.getRevokedAt() != null) {
			throw new UnauthorizedException("Refresh token revoked");
		}
		if (stored.getExpiresAt().isBefore(Instant.now())) {
			throw new UnauthorizedException("Refresh token expired");
		}
		boolean ok = passwordHasher.verify(secret.toCharArray(), stored.getSecretSalt(), stored.getSecretHash());
		if (!ok) {
			throw new UnauthorizedException("Invalid refresh token");
		}

		RefreshTokenIssued next = issueRefreshToken(stored.getUser(), request);
		stored.setRevokedAt(Instant.now());
		stored.setReplacedById(next.id);
		refreshTokenRepository.save(stored);

		if (stored.getUser().getStatus() == UserStatus.DISABLED) {
			throw new UnauthorizedException("User is disabled");
		}
		if (stored.getUser().getStatus() == UserStatus.FROZEN) {
			throw new UnauthorizedException("User is frozen");
		}

		JwtService.TokenPair access = jwtService.issueAccessToken(stored.getUser().getId(), stored.getUser().getEmail(),
			stored.getUser().getRole().name());
		return new SessionTokens(access.token(), access.expiresAt(), next.token, next.expiresAt);
	}

	private SessionTokens refreshForClient(ClientRefreshToken stored, String secret, HttpServletRequest request) {
		if (stored.getRevokedAt() != null) {
			throw new UnauthorizedException("Refresh token revoked");
		}
		if (stored.getExpiresAt().isBefore(Instant.now())) {
			throw new UnauthorizedException("Refresh token expired");
		}
		boolean ok = passwordHasher.verify(secret.toCharArray(), stored.getSecretSalt(), stored.getSecretHash());
		if (!ok) {
			throw new UnauthorizedException("Invalid refresh token");
		}

		Client client = clientRepository.findById(stored.getClientId())
			.orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));
		if (client.getStatus() == ClientStatus.DISABLED) {
			throw new UnauthorizedException("User is disabled");
		}
		if (client.getStatus() == ClientStatus.FROZEN) {
			throw new UnauthorizedException("User is frozen");
		}

		RefreshTokenIssued next = issueRefreshToken(client, request);
		stored.setRevokedAt(Instant.now());
		stored.setReplacedById(next.id);
		clientRefreshTokenRepository.save(stored);

		Long subjectId = ActorIds.toClientSubjectId(client.getId());
		JwtService.TokenPair access = jwtService.issueAccessToken(subjectId, client.getEmail(), "CUSTOMER");
		return new SessionTokens(access.token(), access.expiresAt(), next.token, next.expiresAt);
	}

	private RefreshTokenIssued issueRefreshToken(User user, HttpServletRequest request) {
		String id = UUID.randomUUID().toString();
		String secret = randomSecret();
		PasswordHasher.SaltAndHash sh = passwordHasher.hash(secret.toCharArray());
		Instant exp = Instant.now().plus(refreshTtlDays, ChronoUnit.DAYS);

		String ip = request == null ? null : request.getRemoteAddr();
		String ua = request == null ? null : request.getHeader("User-Agent");

		refreshTokenRepository.save(RefreshToken.builder()
			.id(id)
			.user(user)
			.secretSalt(sh.getSaltBase64())
			.secretHash(sh.getHashBase64())
			.expiresAt(exp)
			.ipAddress(ip)
			.userAgent(ua)
			.build());

		return new RefreshTokenIssued(id, id + "." + secret, exp);
	}

	private RefreshTokenIssued issueRefreshToken(Client client, HttpServletRequest request) {
		String id = UUID.randomUUID().toString();
		String secret = randomSecret();
		PasswordHasher.SaltAndHash sh = passwordHasher.hash(secret.toCharArray());
		Instant exp = Instant.now().plus(refreshTtlDays, ChronoUnit.DAYS);

		String ip = request == null ? null : request.getRemoteAddr();
		String ua = request == null ? null : request.getHeader("User-Agent");

		clientRefreshTokenRepository.save(ClientRefreshToken.builder()
			.id(id)
			.clientId(client.getId())
			.secretSalt(sh.getSaltBase64())
			.secretHash(sh.getHashBase64())
			.expiresAt(exp)
			.ipAddress(ip)
			.userAgent(ua)
			.build());

		return new RefreshTokenIssued(id, id + "." + secret, exp);
	}

	private String randomSecret() {
		byte[] bytes = new byte[48];
		RANDOM.nextBytes(bytes);
		return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
	}

	private ParsedRefresh parse(String token) {
		if (token == null || token.isBlank()) {
			throw new UnauthorizedException("Missing refresh token");
		}
		int dot = token.indexOf('.');
		if (dot <= 0 || dot >= token.length() - 1) {
			throw new UnauthorizedException("Invalid refresh token");
		}
		String id = token.substring(0, dot);
		String secret = token.substring(dot + 1);
		if (id.length() != 36) {
			throw new UnauthorizedException("Invalid refresh token");
		}
		return new ParsedRefresh(id, secret);
	}

	private record ParsedRefresh(String id, String secret) {
	}

	private record RefreshTokenIssued(String id, String token, Instant expiresAt) {
	}

	public record SessionTokens(String accessToken, Instant accessExpiresAt, String refreshToken, Instant refreshExpiresAt) {
	}
}
