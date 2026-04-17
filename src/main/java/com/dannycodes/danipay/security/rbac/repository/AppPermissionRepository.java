package com.dannycodes.danipay.security.rbac.repository;

import com.dannycodes.danipay.security.rbac.entity.AppPermission;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppPermissionRepository extends JpaRepository<AppPermission, Long> {
	Optional<AppPermission> findByCode(String code);
}

