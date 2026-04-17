package com.dannycodes.danipay.auth.service;

import com.dannycodes.danipay.auth.dto.AuthResponse;
import com.dannycodes.danipay.auth.dto.ChangePasswordRequest;
import com.dannycodes.danipay.auth.dto.LoginRequest;
import com.dannycodes.danipay.auth.dto.RefreshRequest;
import com.dannycodes.danipay.auth.dto.RegisterRequest;
import com.dannycodes.danipay.auth.entity.Client;
import com.dannycodes.danipay.auth.entity.ClientStatus;
import com.dannycodes.danipay.auth.entity.User;
import com.dannycodes.danipay.auth.entity.UserRole;
import com.dannycodes.danipay.auth.repository.ClientRepository;
import com.dannycodes.danipay.auth.repository.UserRepository;
import com.dannycodes.danipay.audit.service.AuditService;
import com.dannycodes.danipay.common.web.ConflictException;
import com.dannycodes.danipay.common.web.UnauthorizedException;
import com.dannycodes.danipay.compliance.entity.CustomerProfile;
import com.dannycodes.danipay.compliance.entity.KycTier;
import com.dannycodes.danipay.compliance.repository.CustomerProfileRepository;
import com.dannycodes.danipay.security.ActorIds;
import com.dannycodes.danipay.security.JwtService;
import com.dannycodes.danipay.security.CurrentUser;
import com.dannycodes.danipay.verification.entity.OtpChannel;
import com.dannycodes.danipay.verification.service.OtpService;
import com.dannycodes.danipay.wallet.entity.Wallet;
import com.dannycodes.danipay.wallet.service.WalletEngineService;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthAppService {

	private final AuthService authService;
	private final UserRepository userRepository;
	private final ClientRepository clientRepository;
	private final JwtService jwtService;
	private final WalletEngineService walletEngineService;
	private final CustomerProfileRepository customerProfileRepository;
	private final AuditService auditService;
	private final OtpService otpService;
	private final SessionService sessionService;

	public AuthResponse register(RegisterRequest request, HttpServletRequest httpRequest) {
		String firstName = requireName(request.getFirstName(), "firstName");
		String lastName = requireName(request.getLastName(), "lastName");
		String middleName = optionalName(request.getMiddleName());
		try {
			Client client = authService.registerClient(
				request.getEmail(),
				request.getPhoneNumber(),
				request.getPassword(),
				firstName,
				lastName,
				middleName
			);
			Long subjectId = ActorIds.toClientSubjectId(client.getId());
			upsertRegistrationNames(subjectId, firstName, lastName, middleName);
			Wallet wallet = walletEngineService.createWallet(subjectId, "NGN");

			SessionService.SessionTokens tokens = sessionService.createSession(client, httpRequest);
			String message = sendVerificationOtpForChoice(subjectId, OtpService.parseOptionalChannel(request.getOtpChannel()));
			auditService.log(subjectId, "AUTH_REGISTER", "Client", String.valueOf(client.getId()), httpRequest, Map.of());

			return AuthResponse.builder()
				.userId(subjectId)
				.token(tokens.accessToken())
				.expiresAt(tokens.accessExpiresAt())
				.walletId(wallet.getId())
				.refreshToken(tokens.refreshToken())
				.refreshExpiresAt(tokens.refreshExpiresAt())
				.message(message)
				.build();
		} catch (ConflictException ex) {
			Client existing = resolveUnverifiedExistingClient(request);
			if (existing == null) {
				throw ex;
			}

			Client loggedIn;
			try {
				String resumeIdentifier = existing.getEmail() == null || existing.getEmail().isBlank()
					? existing.getPhoneNumber()
					: existing.getEmail();
				loggedIn = authService.loginClient(resumeIdentifier, request.getPassword());
			} catch (UnauthorizedException ignored) {
				throw new ConflictException("Registration already started. Re-submit with the same credentials to continue verification.");
			}

			Long subjectId = ActorIds.toClientSubjectId(loggedIn.getId());
			upsertRegistrationNames(subjectId, firstName, lastName, middleName);

			SessionService.SessionTokens tokens = sessionService.createSession(loggedIn, httpRequest);
			Wallet wallet = walletEngineService.createWallet(subjectId, "NGN");
			String otpMessage = sendVerificationOtpForChoice(subjectId, OtpService.parseOptionalChannel(request.getOtpChannel()));
			String message = "Registration already started. " + otpMessage;
			auditService.log(subjectId, "AUTH_REGISTER_RESUME", "Client", String.valueOf(loggedIn.getId()), httpRequest, Map.of());

			return AuthResponse.builder()
				.userId(subjectId)
				.token(tokens.accessToken())
				.expiresAt(tokens.accessExpiresAt())
				.walletId(wallet.getId())
				.refreshToken(tokens.refreshToken())
				.refreshExpiresAt(tokens.refreshExpiresAt())
				.message(message)
				.build();
		}
	}

	public AuthResponse login(LoginRequest request, HttpServletRequest httpRequest) {
		try {
			User user = authService.login(request.getIdentifier(), request.getPassword());
			SessionService.SessionTokens tokens = sessionService.createSession(user, httpRequest);
			Wallet wallet = (user.getRole() == UserRole.AGENT)
				? walletEngineService.createAgentWallet(user.getId(), "NGN")
				: walletEngineService.createWallet(user.getId(), "NGN");
			String message = "Login successful";
			if (!user.isEmailVerified() || !user.isPhoneVerified()) {
				message = sendVerificationOtpForChoice(user.getId(), OtpService.parseOptionalChannel(request.getOtpChannel()));
			}
			auditService.log(user.getId(), "AUTH_LOGIN", "User", String.valueOf(user.getId()), httpRequest, Map.of());
			return AuthResponse.builder()
				.userId(user.getId())
				.token(tokens.accessToken())
				.expiresAt(tokens.accessExpiresAt())
				.walletId(wallet.getId())
				.refreshToken(tokens.refreshToken())
				.refreshExpiresAt(tokens.refreshExpiresAt())
				.message(message)
				.build();
		} catch (UnauthorizedException ex) {
			if (!"Invalid credentials".equals(ex.getMessage())) {
				throw ex;
			}
			Client client = authService.loginClient(request.getIdentifier(), request.getPassword());
			Long subjectId = ActorIds.toClientSubjectId(client.getId());
			SessionService.SessionTokens tokens = sessionService.createSession(client, httpRequest);
			Wallet wallet = walletEngineService.createWallet(subjectId, "NGN");
			String message = "Login successful";
			if (!client.isEmailVerified() || !client.isPhoneVerified()) {
				message = sendVerificationOtpForChoice(subjectId, OtpService.parseOptionalChannel(request.getOtpChannel()));
			}
			auditService.log(subjectId, "AUTH_LOGIN", "Client", String.valueOf(client.getId()), httpRequest, Map.of());
			return AuthResponse.builder()
				.userId(subjectId)
				.token(tokens.accessToken())
				.expiresAt(tokens.accessExpiresAt())
				.walletId(wallet.getId())
				.refreshToken(tokens.refreshToken())
				.refreshExpiresAt(tokens.refreshExpiresAt())
				.message(message)
				.build();
		}
	}

	public AuthResponse refresh(RefreshRequest request, HttpServletRequest httpRequest) {
		SessionService.SessionTokens tokens = sessionService.refresh(request.getRefreshToken(), httpRequest);
		Long subjectId = jwtService.getUserId(jwtService.parseAndValidate(tokens.accessToken()));
		Wallet wallet;
		String entityType;
		String entityId;
		if (ActorIds.isClientSubjectId(subjectId)) {
			Long clientId = ActorIds.toClientId(subjectId);
			authService.getClient(clientId);
			wallet = walletEngineService.createWallet(subjectId, "NGN");
			entityType = "Client";
			entityId = String.valueOf(clientId);
		} else {
			User user = authService.getUser(subjectId);
			wallet = (user.getRole() == UserRole.AGENT)
				? walletEngineService.createAgentWallet(subjectId, "NGN")
				: walletEngineService.createWallet(subjectId, "NGN");
			entityType = "User";
			entityId = String.valueOf(subjectId);
		}
		auditService.log(subjectId, "AUTH_REFRESH", entityType, entityId, httpRequest, Map.of());
		return AuthResponse.builder()
			.userId(subjectId)
			.token(tokens.accessToken())
			.expiresAt(tokens.accessExpiresAt())
			.walletId(wallet.getId())
			.refreshToken(tokens.refreshToken())
			.refreshExpiresAt(tokens.refreshExpiresAt())
			.message("Token refreshed successfully")
			.build();
	}

	public Map<String, Object> logout(HttpServletRequest httpRequest) {
		Long userId = CurrentUser.id();
		sessionService.logoutAll(userId);
		String entityType = ActorIds.isClientSubjectId(userId) ? "Client" : "User";
		String entityId = ActorIds.isClientSubjectId(userId) ? String.valueOf(ActorIds.toClientId(userId)) : String.valueOf(userId);
		auditService.log(userId, "AUTH_LOGOUT", entityType, entityId, httpRequest, Map.of());
		return Map.of("success", true);
	}

	public Map<String, Object> changePassword(ChangePasswordRequest request, HttpServletRequest httpRequest) {
		if (request == null) {
			throw new IllegalArgumentException("request is required");
		}
		Long subjectId = CurrentUser.id();
		authService.changePasswordForSubject(subjectId, request.getCurrentPassword(), request.getNewPassword());
		sessionService.logoutAll(subjectId);
		String entityType = ActorIds.isClientSubjectId(subjectId) ? "Client" : "User";
		String entityId = ActorIds.isClientSubjectId(subjectId) ? String.valueOf(ActorIds.toClientId(subjectId)) : String.valueOf(subjectId);
		auditService.log(subjectId, "AUTH_PASSWORD_CHANGE", entityType, entityId, httpRequest, Map.of());
		return Map.of("success", true, "message", "Password updated successfully. Please login again.");
	}

	private String sendVerificationOtpForChoice(Long userId, OtpChannel requestedChannel) {
		OtpChannel channel = requestedChannel == null ? OtpChannel.EMAIL : requestedChannel;
		otpService.sendVerificationOtp(userId, channel);
		return channel == OtpChannel.SMS
			? "OTP has been sent to your phone number"
			: "OTP has been sent to your email";
	}

	private Client resolveUnverifiedExistingClient(RegisterRequest request) {
		Client byEmail = clientRepository.findByEmailIgnoreCase(request.getEmail()).orElse(null);
		Client byPhone = clientRepository.findByPhoneNumber(request.getPhoneNumber()).orElse(null);
		if (byEmail != null && byPhone != null && !byEmail.getId().equals(byPhone.getId())) {
			return null;
		}
		Client existing = byEmail != null ? byEmail : byPhone;
		if (existing == null) {
			return null;
		}
		return existing.getStatus() == ClientStatus.UNVERIFIED ? existing : null;
	}

	private void upsertRegistrationNames(Long subjectId, String firstName, String lastName, String middleName) {
		if (ActorIds.isClientSubjectId(subjectId)) {
			Client client = authService.getClient(ActorIds.toClientId(subjectId));
			boolean changed = false;
			if (!firstName.equals(client.getFirstName())) {
				client.setFirstName(firstName);
				changed = true;
			}
			if (!lastName.equals(client.getLastName())) {
				client.setLastName(lastName);
				changed = true;
			}
			if ((middleName == null && client.getMiddleName() != null)
				|| (middleName != null && !middleName.equals(client.getMiddleName()))) {
				client.setMiddleName(middleName);
				changed = true;
			}
			if (changed) {
				clientRepository.save(client);
			}
			return;
		}

		User user = authService.getUser(subjectId);
		boolean changed = false;
		if (!firstName.equals(user.getFirstName())) {
			user.setFirstName(firstName);
			changed = true;
		}
		if (!lastName.equals(user.getLastName())) {
			user.setLastName(lastName);
			changed = true;
		}
		if ((middleName == null && user.getMiddleName() != null)
			|| (middleName != null && !middleName.equals(user.getMiddleName()))) {
			user.setMiddleName(middleName);
			changed = true;
		}
		if (changed) {
			userRepository.save(user);
		}

		CustomerProfile profile = customerProfileRepository.findBySubjectId(subjectId).orElseGet(() -> CustomerProfile.builder()
			.subjectId(subjectId)
			.tier(KycTier.TIER_0)
			.pep(false)
			.termsAcceptedAt(Instant.now())
			.privacyAcceptedAt(Instant.now())
			.build());

		boolean profileChanged = false;
		if (!firstName.equals(profile.getFirstName())) {
			profile.setFirstName(firstName);
			profileChanged = true;
		}
		if (!lastName.equals(profile.getLastName())) {
			profile.setLastName(lastName);
			profileChanged = true;
		}
		if ((middleName == null && profile.getMiddleName() != null)
			|| (middleName != null && !middleName.equals(profile.getMiddleName()))) {
			profile.setMiddleName(middleName);
			profileChanged = true;
		}
		if (profile.getId() == null || profileChanged) {
			customerProfileRepository.save(profile);
		}
	}

	private String requireName(String value, String fieldName) {
		if (value == null || value.isBlank()) {
			throw new IllegalArgumentException(fieldName + " is required");
		}
		return value.trim();
	}

	private String optionalName(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}
		return value.trim();
	}
}
