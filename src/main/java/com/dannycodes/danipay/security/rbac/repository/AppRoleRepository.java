package com.dannycodes.danipay.security.rbac.repository;

import com.dannycodes.danipay.security.rbac.entity.AppRole;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppRoleRepository extends JpaRepository<AppRole, Long> {
	@EntityGraph(attributePaths = {"permissions"})
	Optional<AppRole> findByName(String name);

	@EntityGraph(attributePaths = {"permissions"})
	List<AppRole> findAllBy();
}
