package com.dannycodes.danipay.auth.dto;

import java.time.Instant;
import java.util.List;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class AdminUserResponse {
	Long id;
	String email;
	String phoneNumber;
	String firstName;
	String lastName;
	String middleName;
	String status;
	String legacyRole;
	boolean superUser;
	List<RoleObjectResponse> roles;
	boolean emailVerified;
	boolean phoneVerified;
	Instant createdAt;
	Instant updatedAt;
	Long createdBy;
	Long updatedBy;
}
