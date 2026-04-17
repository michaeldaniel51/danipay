package com.dannycodes.danipay.security.rbac.dto;

import java.util.List;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class UserAuthoritiesResponse {
	Long userId;
	List<String> authorities;
}

