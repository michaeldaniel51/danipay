package com.dannycodes.danipay.security.rbac.dto;

import java.util.List;
import lombok.Data;

@Data
public class UpdateRolePermissionsRequest {
	private List<String> permissionCodes;
}

