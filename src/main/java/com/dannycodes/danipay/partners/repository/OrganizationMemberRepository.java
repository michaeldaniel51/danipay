package com.dannycodes.danipay.partners.repository;

import com.dannycodes.danipay.partners.entity.OrganizationMember;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrganizationMemberRepository extends JpaRepository<OrganizationMember, Long> {
	Optional<OrganizationMember> findByOrganization_IdAndUser_Id(Long organizationId, Long userId);

	Optional<OrganizationMember> findByIdAndOrganization_Id(Long memberId, Long organizationId);

	List<OrganizationMember> findAllByOrganization_Id(Long organizationId);

	List<OrganizationMember> findAllByOrganization_IdAndSupervisor_Id(Long organizationId, Long supervisorMemberId);

	List<OrganizationMember> findAllByUser_Id(Long userId);

	@Query("""
		select m from OrganizationMember m
		join fetch m.user u
		join fetch m.organization o
		left join fetch m.supervisor s
		left join fetch s.user su
		where o.id = :organizationId
		""")
	List<OrganizationMember> findAllByOrganizationIdWithDetails(@Param("organizationId") Long organizationId);

	@Query("""
		select m from OrganizationMember m
		join fetch m.user u
		join fetch m.organization o
		left join fetch m.supervisor s
		left join fetch s.user su
		where o.id = :organizationId and s.id = :supervisorMemberId
		""")
	List<OrganizationMember> findAllByOrganizationIdAndSupervisorIdWithDetails(@Param("organizationId") Long organizationId,
		@Param("supervisorMemberId") Long supervisorMemberId);

	@Query("""
		select m from OrganizationMember m
		join fetch m.user u
		join fetch m.organization o
		left join fetch m.supervisor s
		left join fetch s.user su
		where o.id = :organizationId and m.id = :memberId
		""")
	Optional<OrganizationMember> findByIdAndOrganizationIdWithDetails(@Param("memberId") Long memberId,
		@Param("organizationId") Long organizationId);
}
