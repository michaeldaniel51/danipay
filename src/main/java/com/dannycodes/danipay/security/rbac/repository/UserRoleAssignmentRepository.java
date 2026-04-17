package com.dannycodes.danipay.security.rbac.repository;

import com.dannycodes.danipay.security.rbac.entity.UserRoleAssignment;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRoleAssignmentRepository extends JpaRepository<UserRoleAssignment, Long> {
	@EntityGraph(attributePaths = {"role", "role.permissions"})
	List<UserRoleAssignment> findAllByUser_Id(Long userId);

	void deleteAllByUser_Id(Long userId);
}

