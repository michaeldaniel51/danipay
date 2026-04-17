package com.dannycodes.danipay.auth.dto;

import com.dannycodes.danipay.auth.entity.UserStatus;
import lombok.Data;

@Data
public class UpdateUserStatusRequest {
	private UserStatus status;
}

