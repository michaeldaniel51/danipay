package com.dannycodes.danipay.auth.service;

import com.dannycodes.danipay.auth.entity.Client;
import com.dannycodes.danipay.auth.entity.ClientStatus;
import com.dannycodes.danipay.auth.entity.User;
import com.dannycodes.danipay.auth.entity.UserRole;
import com.dannycodes.danipay.auth.entity.UserStatus;
import com.dannycodes.danipay.auth.repository.ClientRepository;
import com.dannycodes.danipay.auth.repository.UserRepository;
import com.dannycodes.danipay.common.web.ConflictException;
import com.dannycodes.danipay.common.web.NotFoundException;
import com.dannycodes.danipay.common.web.UnauthorizedException;
import com.dannycodes.danipay.security.ActorIds;
import com.dannycodes.danipay.security.rbac.service.RbacService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

	private final UserRepository userRepository;
	private final ClientRepository clientRepository;
	private final PasswordHasher passwordHasher;
	private final RbacService rbacService;

	@Transactional
	public User register(String email, String phoneNumber, String password, String firstName, String lastName, String middleName) {
		if (email == null || email.isBlank()) {
			throw new IllegalArgumentException("email is required");
		}
		if (phoneNumber == null || phoneNumber.isBlank()) {
			throw new IllegalArgumentException("phoneNumber is required");
		}
		validatePassword(password);
		String normalizedFirstName = requireName(firstName, "firstName");
		String normalizedLastName = requireName(lastName, "lastName");
		String normalizedMiddleName = optionalName(middleName);

		if (userRepository.findByEmailIgnoreCase(email).isPresent()) {
			throw new ConflictException("email already registered");
		}
		if (userRepository.findByPhoneNumber(phoneNumber).isPresent()) {
			throw new ConflictException("phoneNumber already registered");
		}
		if (clientRepository.findByEmailIgnoreCase(email).isPresent()) {
			throw new ConflictException("email already registered");
		}
		if (clientRepository.findByPhoneNumber(phoneNumber).isPresent()) {
			throw new ConflictException("phoneNumber already registered");
		}

		PasswordHasher.SaltAndHash sh = passwordHasher.hash(password.toCharArray());
		User saved = userRepository.save(User.builder()
			.email(email.toLowerCase())
			.phoneNumber(phoneNumber)
			.firstName(normalizedFirstName)
			.lastName(normalizedLastName)
			.middleName(normalizedMiddleName)
			.passwordSalt(sh.getSaltBase64())
			.passwordHash(sh.getHashBase64())
			.status(UserStatus.UNVERIFIED)
			.role(UserRole.USER)
			.emailVerified(false)
			.phoneVerified(false)
			.build());

		rbacService.ensureUserHasRole(saved.getId(), "CUSTOMER");
		return saved;
	}

	@Transactional
	public Client registerClient(String email, String phoneNumber, String password, String firstName, String lastName, String middleName) {
		if (email == null || email.isBlank()) {
			throw new IllegalArgumentException("email is required");
		}
		if (phoneNumber == null || phoneNumber.isBlank()) {
			throw new IllegalArgumentException("phoneNumber is required");
		}
		validatePassword(password);
		String normalizedFirstName = requireName(firstName, "firstName");
		String normalizedLastName = requireName(lastName, "lastName");
		String normalizedMiddleName = optionalName(middleName);

		if (clientRepository.findByEmailIgnoreCase(email).isPresent()) {
			throw new ConflictException("email already registered");
		}
		if (clientRepository.findByPhoneNumber(phoneNumber).isPresent()) {
			throw new ConflictException("phoneNumber already registered");
		}
		if (userRepository.findByEmailIgnoreCase(email).isPresent()) {
			throw new ConflictException("email already registered");
		}
		if (userRepository.findByPhoneNumber(phoneNumber).isPresent()) {
			throw new ConflictException("phoneNumber already registered");
		}

		PasswordHasher.SaltAndHash sh = passwordHasher.hash(password.toCharArray());
		return clientRepository.save(Client.builder()
			.email(email.toLowerCase())
			.phoneNumber(phoneNumber)
			.firstName(normalizedFirstName)
			.lastName(normalizedLastName)
			.middleName(normalizedMiddleName)
			.passwordSalt(sh.getSaltBase64())
			.passwordHash(sh.getHashBase64())
			.status(ClientStatus.UNVERIFIED)
			.emailVerified(false)
			.phoneVerified(false)
			.build());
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

	@Transactional
	public User login(String identifier, String password) {
		if (identifier == null || identifier.isBlank()) {
			throw new IllegalArgumentException("identifier is required");
		}
		if (password == null || password.isBlank()) {
			throw new IllegalArgumentException("password is required");
		}

		String normalizedIdentifier = identifier.trim();
		User user = userRepository.findByPhoneNumber(normalizedIdentifier)
			.or(() -> userRepository.findByEmailIgnoreCase(normalizedIdentifier))
			.orElseThrow(() -> new UnauthorizedException("Invalid credentials"));

		if (user.getStatus() == UserStatus.DISABLED) {
			throw new UnauthorizedException("User is disabled");
		}
		if (user.getStatus() == UserStatus.FROZEN) {
			throw new UnauthorizedException("User is frozen");
		}

		boolean ok = passwordHasher.verify(password.toCharArray(), user.getPasswordSalt(), user.getPasswordHash());
		if (!ok) {
			throw new UnauthorizedException("Invalid credentials");
		}
		return user;
	}

	@Transactional
	public Client loginClient(String identifier, String password) {
		if (identifier == null || identifier.isBlank()) {
			throw new IllegalArgumentException("identifier is required");
		}
		if (password == null || password.isBlank()) {
			throw new IllegalArgumentException("password is required");
		}

		String normalizedIdentifier = identifier.trim();
		Client client = clientRepository.findByPhoneNumber(normalizedIdentifier)
			.or(() -> clientRepository.findByEmailIgnoreCase(normalizedIdentifier))
			.orElseThrow(() -> new UnauthorizedException("Invalid credentials"));

		if (client.getStatus() == ClientStatus.DISABLED) {
			throw new UnauthorizedException("User is disabled");
		}
		if (client.getStatus() == ClientStatus.FROZEN) {
			throw new UnauthorizedException("User is frozen");
		}

		boolean ok = passwordHasher.verify(password.toCharArray(), client.getPasswordSalt(), client.getPasswordHash());
		if (!ok) {
			throw new UnauthorizedException("Invalid credentials");
		}
		return client;
	}

	@Transactional(readOnly = true)
	public User getUser(Long userId) {
		return userRepository.findById(userId)
			.orElseThrow(() -> new NotFoundException("User not found: " + userId));
	}

	@Transactional(readOnly = true)
	public Client getClient(Long clientId) {
		return clientRepository.findById(clientId)
			.orElseThrow(() -> new NotFoundException("Client not found: " + clientId));
	}

	@Transactional
	public void updateUserPassword(Long userId, String newPassword) {
		validatePassword(newPassword);
		User user = getUser(userId);
		PasswordHasher.SaltAndHash sh = passwordHasher.hash(newPassword.toCharArray());
		user.setPasswordSalt(sh.getSaltBase64());
		user.setPasswordHash(sh.getHashBase64());
		userRepository.save(user);
	}

	@Transactional
	public void changePasswordForSubject(Long subjectId, String currentPassword, String newPassword) {
		if (currentPassword == null || currentPassword.isBlank()) {
			throw new IllegalArgumentException("currentPassword is required");
		}
		validatePassword(newPassword);
		if (currentPassword.equals(newPassword)) {
			throw new IllegalArgumentException("newPassword must be different from currentPassword");
		}

		if (ActorIds.isClientSubjectId(subjectId)) {
			Client client = getClient(ActorIds.toClientId(subjectId));
			boolean ok = passwordHasher.verify(currentPassword.toCharArray(), client.getPasswordSalt(), client.getPasswordHash());
			if (!ok) {
				throw new UnauthorizedException("Current password is incorrect");
			}
			PasswordHasher.SaltAndHash sh = passwordHasher.hash(newPassword.toCharArray());
			client.setPasswordSalt(sh.getSaltBase64());
			client.setPasswordHash(sh.getHashBase64());
			clientRepository.save(client);
			return;
		}

		User user = getUser(subjectId);
		boolean ok = passwordHasher.verify(currentPassword.toCharArray(), user.getPasswordSalt(), user.getPasswordHash());
		if (!ok) {
			throw new UnauthorizedException("Current password is incorrect");
		}
		PasswordHasher.SaltAndHash sh = passwordHasher.hash(newPassword.toCharArray());
		user.setPasswordSalt(sh.getSaltBase64());
		user.setPasswordHash(sh.getHashBase64());
		userRepository.save(user);
	}

	private void validatePassword(String password) {
		if (password == null || password.length() < 8) {
			throw new IllegalArgumentException("password must be at least 8 characters");
		}
	}
}
