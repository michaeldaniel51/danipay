package com.dannycodes.danipay.auth.service;

import com.dannycodes.danipay.auth.entity.User;
import com.dannycodes.danipay.auth.entity.UserStatus;
import com.dannycodes.danipay.auth.repository.UserRepository;
import com.dannycodes.danipay.common.web.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminUserAdminService {

	private final UserRepository userRepository;

	@Transactional
	public User updateStatus(Long userId, UserStatus status) {
		if (userId == null) {
			throw new IllegalArgumentException("userId is required");
		}
		if (status == null) {
			throw new IllegalArgumentException("status is required");
		}
		if (!(status == UserStatus.ACTIVE || status == UserStatus.FROZEN || status == UserStatus.DISABLED)) {
			throw new IllegalArgumentException("status must be ACTIVE, FROZEN or DISABLED");
		}
		User user = userRepository.findById(userId).orElseThrow(() -> new NotFoundException("User not found: " + userId));
		user.setStatus(status);
		return userRepository.save(user);
	}
}

