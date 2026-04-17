package com.dannycodes.danipay.security.rbac.entity;

import com.dannycodes.danipay.common.entity.AuditedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.HashSet;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "app_roles", uniqueConstraints = {
	@UniqueConstraint(name = "uq_app_role_name", columnNames = {"name"})
})
public class AppRole extends AuditedEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 40)
	private String name;

	@Column(nullable = false, length = 240)
	private String description;

	@Builder.Default
	@ManyToMany(fetch = FetchType.LAZY)
	@JoinTable(name = "app_role_permissions",
		joinColumns = @JoinColumn(name = "roleId", nullable = false),
		inverseJoinColumns = @JoinColumn(name = "permissionId", nullable = false),
		uniqueConstraints = @UniqueConstraint(name = "uq_app_role_permission", columnNames = {"roleId", "permissionId"}))
	private Set<AppPermission> permissions = new HashSet<>();
}

