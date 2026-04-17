package com.dannycodes.danipay.auth.service;

import com.dannycodes.danipay.auth.entity.Client;
import com.dannycodes.danipay.auth.entity.ClientStatus;
import com.dannycodes.danipay.auth.entity.User;
import com.dannycodes.danipay.auth.entity.UserRole;
import com.dannycodes.danipay.auth.entity.UserStatus;
import com.dannycodes.danipay.auth.repository.ClientRepository;
import com.dannycodes.danipay.auth.repository.UserRepository;
import com.dannycodes.danipay.common.web.NotFoundException;
import com.dannycodes.danipay.security.ActorIds;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ActorAccountService {

	private final UserRepository userRepository;
	private final ClientRepository clientRepository;

	@Transactional(readOnly = true)
	public ActorAccount get(Long subjectId) {
		if (ActorIds.isClientSubjectId(subjectId)) {
			Long clientId = ActorIds.toClientId(subjectId);
			Client client = clientRepository.findById(clientId)
				.orElseThrow(() -> new NotFoundException("Client not found: " + clientId));
			return new ActorAccount(
				subjectId,
				clientId,
				"CLIENT",
				"CUSTOMER",
				client.getEmail(),
				client.getPhoneNumber(),
				client.getFirstName(),
				client.getLastName(),
				client.getMiddleName(),
				client.isEmailVerified(),
				client.isPhoneVerified(),
				client.getStatus().name(),
				client.getCreatedAt()
			);
		}

		User user = userRepository.findById(subjectId)
			.orElseThrow(() -> new NotFoundException("User not found: " + subjectId));
		return new ActorAccount(
			subjectId,
			user.getId(),
			"USER",
			user.getRole().name(),
			user.getEmail(),
			user.getPhoneNumber(),
			user.getFirstName(),
			user.getLastName(),
			user.getMiddleName(),
			user.isEmailVerified(),
			user.isPhoneVerified(),
			user.getStatus().name(),
			user.getCreatedAt()
		);
	}

	@Transactional
	public void updateNames(Long subjectId, String firstName, String lastName, String middleName) {
		if (ActorIds.isClientSubjectId(subjectId)) {
			Long clientId = ActorIds.toClientId(subjectId);
			Client client = clientRepository.findById(clientId)
				.orElseThrow(() -> new NotFoundException("Client not found: " + clientId));
			client.setFirstName(firstName);
			client.setLastName(lastName);
			client.setMiddleName(middleName);
			clientRepository.save(client);
			return;
		}

		User user = userRepository.findById(subjectId)
			.orElseThrow(() -> new NotFoundException("User not found: " + subjectId));
		user.setFirstName(firstName);
		user.setLastName(lastName);
		user.setMiddleName(middleName);
		userRepository.save(user);
	}

	@Transactional(readOnly = true)
	public boolean isActive(Long subjectId) {
		if (ActorIds.isClientSubjectId(subjectId)) {
			Client client = clientRepository.findById(ActorIds.toClientId(subjectId))
				.orElseThrow(() -> new NotFoundException("Client not found: " + subjectId));
			return client.getStatus() == ClientStatus.ACTIVE;
		}
		User user = userRepository.findById(subjectId)
			.orElseThrow(() -> new NotFoundException("User not found: " + subjectId));
		return user.getStatus() == UserStatus.ACTIVE;
	}

	public record ActorAccount(
		Long subjectId,
		Long entityId,
		String entityType,
		String role,
		String email,
		String phoneNumber,
		String firstName,
		String lastName,
		String middleName,
		boolean emailVerified,
		boolean phoneVerified,
		String status,
		Instant createdAt
	) {
		public boolean isAgent() {
			return UserRole.AGENT.name().equals(role);
		}
	}
}
