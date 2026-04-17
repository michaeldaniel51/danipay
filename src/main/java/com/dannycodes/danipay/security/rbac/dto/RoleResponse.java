package com.dannycodes.danipay.security.rbac.dto;

import java.util.List;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class RoleResponse {
	Long id;
	String name;
	String description;
	List<String> permissions;
}

