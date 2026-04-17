package com.dannycodes.danipay.auth.dto;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class RoleObjectResponse {
	Long id;
	String name;
	String description;
}
