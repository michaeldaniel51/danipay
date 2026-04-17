package com.dannycodes.danipay.verification.service;

import com.dannycodes.danipay.auth.entity.Client;
import com.dannycodes.danipay.auth.entity.ClientStatus;
import com.dannycodes.danipay.auth.entity.User;
import com.dannycodes.danipay.auth.entity.UserStatus;
import com.dannycodes.danipay.auth.repository.ClientRepository;
import com.dannycodes.danipay.auth.repository.UserRepository;
import com.dannycodes.danipay.auth.service.PasswordHasher;
import com.dannycodes.danipay.common.web.ConflictException;
import com.dannycodes.danipay.common.web.NotFoundException;
import com.dannycodes.danipay.notification.email.EmailSender;
import com.dannycodes.danipay.notification.sms.SmsSender;
import com.dannycodes.danipay.security.ActorIds;
import com.dannycodes.danipay.verification.entity.ClientOtpCode;
import com.dannycodes.danipay.verification.entity.OtpChannel;
import com.dannycodes.danipay.verification.entity.OtpCode;
import com.dannycodes.danipay.verification.entity.OtpPurpose;
import com.dannycodes.danipay.verification.entity.OtpStatus;
import com.dannycodes.danipay.verification.repository.ClientOtpCodeRepository;
import com.dannycodes.danipay.verification.repository.OtpCodeRepository;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OtpService {

	private static final SecureRandom RANDOM = new SecureRandom();

	private final OtpCodeRepository otpCodeRepository;
	private final ClientOtpCodeRepository clientOtpCodeRepository;
	private final UserRepository userRepository;
	private final ClientRepository clientRepository;
	private final PasswordHasher passwordHasher;
	private final EmailSender emailSender;
	private final SmsSender smsSender;

	@Value("${danipay.otp.ttlMinutes:10}")
	private int ttlMinutes;

	@Value("${danipay.otp.maxAttempts:5}")
	private int maxAttempts;

	@Transactional
	public void sendVerificationOtps(Long subjectId) {
		if (ActorIds.isClientSubjectId(subjectId)) {
			Client client = clientRepository.findById(ActorIds.toClientId(subjectId))
				.orElseThrow(() -> new NotFoundException("Client not found"));
			sendClientOtp(client, OtpChannel.EMAIL, OtpPurpose.VERIFY_EMAIL);
			sendClientOtp(client, OtpChannel.SMS, OtpPurpose.VERIFY_PHONE);
			return;
		}
		User user = userRepository.findById(subjectId).orElseThrow(() -> new NotFoundException("User not found"));
		sendUserOtp(user, OtpChannel.EMAIL, OtpPurpose.VERIFY_EMAIL);
		sendUserOtp(user, OtpChannel.SMS, OtpPurpose.VERIFY_PHONE);
	}

	@Transactional
	public void sendVerificationOtp(Long subjectId, OtpChannel channel) {
		if (channel == null) {
			throw new IllegalArgumentException("channel is required");
		}
		OtpPurpose purpose = channel == OtpChannel.EMAIL ? OtpPurpose.VERIFY_EMAIL : OtpPurpose.VERIFY_PHONE;
		if (ActorIds.isClientSubjectId(subjectId)) {
			Client client = clientRepository.findById(ActorIds.toClientId(subjectId))
				.orElseThrow(() -> new NotFoundException("Client not found"));
			sendClientOtp(client, channel, purpose);
			return;
		}
		User user = userRepository.findById(subjectId).orElseThrow(() -> new NotFoundException("User not found"));
		sendUserOtp(user, channel, purpose);
	}

	@Transactional
	public void resend(Long subjectId, OtpChannel channel) {
		sendVerificationOtp(subjectId, channel);
	}

	@Transactional
	public void verify(Long subjectId, OtpChannel channel, String code) {
		if (code == null || code.isBlank()) {
			throw new IllegalArgumentException("code is required");
		}
		if (channel == null) {
			throw new IllegalArgumentException("channel is required");
		}

		if (ActorIds.isClientSubjectId(subjectId)) {
			verifyClient(subjectId, channel, code);
			return;
		}
		verifyUser(subjectId, channel, code);
	}

	private void verifyUser(Long userId, OtpChannel channel, String code) {
		otpCodeRepository.expireOld(Instant.now());

		OtpPurpose purpose = channel == OtpChannel.EMAIL ? OtpPurpose.VERIFY_EMAIL : OtpPurpose.VERIFY_PHONE;
		OtpCode otp = otpCodeRepository.findTopByUser_IdAndChannelAndPurposeAndStatusOrderByCreatedAtDesc(
			userId,
			channel,
			purpose,
			OtpStatus.ACTIVE
		)
			.orElseThrow(() -> new ConflictException("No active OTP. Please resend."));

		if (otp.getExpiresAt().isBefore(Instant.now())) {
			otp.setStatus(OtpStatus.EXPIRED);
			otpCodeRepository.save(otp);
			throw new ConflictException("OTP expired. Please resend.");
		}

		if (otp.getAttempts() >= maxAttempts) {
			otp.setStatus(OtpStatus.EXPIRED);
			otpCodeRepository.save(otp);
			throw new ConflictException("Too many attempts. Please resend.");
		}

		boolean ok = passwordHasher.verify(code.toCharArray(), otp.getCodeSalt(), otp.getCodeHash());
		otp.setAttempts(otp.getAttempts() + 1);
		if (!ok) {
			otpCodeRepository.save(otp);
			throw new ConflictException("Invalid OTP");
		}

		otp.setStatus(OtpStatus.USED);
		otp.setUsedAt(Instant.now());
		otpCodeRepository.save(otp);

		User user = userRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found"));
		if (channel == OtpChannel.EMAIL) {
			user.setEmailVerified(true);
			user.setEmailVerifiedAt(Instant.now());
		} else {
			user.setPhoneVerified(true);
			user.setPhoneVerifiedAt(Instant.now());
		}

		if (user.isEmailVerified() && user.isPhoneVerified()) {
			if (user.getStatus() != UserStatus.DISABLED && user.getStatus() != UserStatus.FROZEN) {
				user.setStatus(UserStatus.ACTIVE);
			}
		} else {
			if (user.getStatus() != UserStatus.DISABLED && user.getStatus() != UserStatus.FROZEN) {
				user.setStatus(UserStatus.UNVERIFIED);
			}
		}
		userRepository.save(user);
	}

	private void verifyClient(Long subjectId, OtpChannel channel, String code) {
		Long clientId = ActorIds.toClientId(subjectId);
		clientOtpCodeRepository.expireOld(Instant.now());

		OtpPurpose purpose = channel == OtpChannel.EMAIL ? OtpPurpose.VERIFY_EMAIL : OtpPurpose.VERIFY_PHONE;
		ClientOtpCode otp = clientOtpCodeRepository.findTopByClientIdAndChannelAndPurposeAndStatusOrderByCreatedAtDesc(
			clientId,
			channel,
			purpose,
			OtpStatus.ACTIVE
		)
			.orElseThrow(() -> new ConflictException("No active OTP. Please resend."));

		if (otp.getExpiresAt().isBefore(Instant.now())) {
			otp.setStatus(OtpStatus.EXPIRED);
			clientOtpCodeRepository.save(otp);
			throw new ConflictException("OTP expired. Please resend.");
		}

		if (otp.getAttempts() >= maxAttempts) {
			otp.setStatus(OtpStatus.EXPIRED);
			clientOtpCodeRepository.save(otp);
			throw new ConflictException("Too many attempts. Please resend.");
		}

		boolean ok = passwordHasher.verify(code.toCharArray(), otp.getCodeSalt(), otp.getCodeHash());
		otp.setAttempts(otp.getAttempts() + 1);
		if (!ok) {
			clientOtpCodeRepository.save(otp);
			throw new ConflictException("Invalid OTP");
		}

		otp.setStatus(OtpStatus.USED);
		otp.setUsedAt(Instant.now());
		clientOtpCodeRepository.save(otp);

		Client client = clientRepository.findById(clientId).orElseThrow(() -> new NotFoundException("Client not found"));
		if (channel == OtpChannel.EMAIL) {
			client.setEmailVerified(true);
			client.setEmailVerifiedAt(Instant.now());
		} else {
			client.setPhoneVerified(true);
			client.setPhoneVerifiedAt(Instant.now());
		}

		if (client.isEmailVerified() && client.isPhoneVerified()) {
			if (client.getStatus() != ClientStatus.DISABLED && client.getStatus() != ClientStatus.FROZEN) {
				client.setStatus(ClientStatus.ACTIVE);
			}
		} else {
			if (client.getStatus() != ClientStatus.DISABLED && client.getStatus() != ClientStatus.FROZEN) {
				client.setStatus(ClientStatus.UNVERIFIED);
			}
		}
		clientRepository.save(client);
	}

	private void sendUserOtp(User user, OtpChannel channel, OtpPurpose purpose) {
		otpCodeRepository.expireActiveForChannelAndPurpose(user.getId(), channel, purpose);

		String code = generateCode();
		PasswordHasher.SaltAndHash sh = passwordHasher.hash(code.toCharArray());

		OtpCode otp = OtpCode.builder()
			.user(user)
			.channel(channel)
			.purpose(purpose)
			.status(OtpStatus.ACTIVE)
			.codeSalt(sh.getSaltBase64())
			.codeHash(sh.getHashBase64())
			.expiresAt(Instant.now().plus(ttlMinutes, ChronoUnit.MINUTES))
			.attempts(0)
			.build();
		otpCodeRepository.save(otp);

		if (channel == OtpChannel.EMAIL) {
			emailSender.send(user.getEmail(), "Verify your email", "Your verification code is: " + code);
		} else {
			smsSender.send(user.getPhoneNumber(), "Your Danipay verification code is: " + code);
		}
	}

	private void sendClientOtp(Client client, OtpChannel channel, OtpPurpose purpose) {
		clientOtpCodeRepository.expireActiveForChannelAndPurpose(client.getId(), channel, purpose);

		String code = generateCode();
		PasswordHasher.SaltAndHash sh = passwordHasher.hash(code.toCharArray());

		ClientOtpCode otp = ClientOtpCode.builder()
			.clientId(client.getId())
			.channel(channel)
			.purpose(purpose)
			.status(OtpStatus.ACTIVE)
			.codeSalt(sh.getSaltBase64())
			.codeHash(sh.getHashBase64())
			.expiresAt(Instant.now().plus(ttlMinutes, ChronoUnit.MINUTES))
			.attempts(0)
			.build();
		clientOtpCodeRepository.save(otp);

		if (channel == OtpChannel.EMAIL) {
			emailSender.send(client.getEmail(), "Verify your email", "Your verification code is: " + code);
		} else {
			smsSender.send(client.getPhoneNumber(), "Your Danipay verification code is: " + code);
		}
	}

	private String generateCode() {
		int n = 100000 + RANDOM.nextInt(900000);
		return String.valueOf(n);
	}

	public static OtpChannel parseChannel(String channel) {
		if (channel == null || channel.isBlank()) {
			throw new IllegalArgumentException("channel is required");
		}
		return OtpChannel.valueOf(channel.trim().toUpperCase(Locale.ROOT));
	}

	public static OtpChannel parseOptionalChannel(String channel) {
		if (channel == null || channel.isBlank()) {
			return null;
		}
		return parseChannel(channel);
	}
}
