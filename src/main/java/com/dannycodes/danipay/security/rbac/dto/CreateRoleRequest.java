package com.dannycodes.danipay.security.rbac.dto;

import lombok.Data;

@Data
public class CreateRoleRequest {
	private String name;
	private String description;
}

