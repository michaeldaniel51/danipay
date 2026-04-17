package com.dannycodes.danipay.auth.repository;

import com.dannycodes.danipay.auth.entity.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {
	Optional<User> findByEmailIgnoreCase(String email);
	Optional<User> findByPhoneNumber(String phoneNumber);
}
