package com.dannycodes.danipay.auth.repository;

import com.dannycodes.danipay.auth.entity.Client;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientRepository extends JpaRepository<Client, Long> {
	Optional<Client> findByEmailIgnoreCase(String email);

	Optional<Client> findByPhoneNumber(String phoneNumber);
}
