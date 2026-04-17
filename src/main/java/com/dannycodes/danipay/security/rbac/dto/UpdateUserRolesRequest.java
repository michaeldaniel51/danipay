package com.dannycodes.danipay.security.rbac.dto;

import java.util.List;
import lombok.Data;

@Data
public class UpdateUserRolesRequest {
	private List<String> roleNames;
}

