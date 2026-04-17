package com.dannycodes.danipay.auth.dto;

import lombok.Data;

@Data
public class ResetUserPasswordRequest {
	private PasswordProvisionMode passwordMode;
	private String newPassword;
}
