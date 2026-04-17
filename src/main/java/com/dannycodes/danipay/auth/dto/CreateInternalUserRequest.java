package com.dannycodes.danipay.auth.dto;

import java.util.List;
import lombok.Data;

@Data
public class CreateInternalUserRequest {
	private String firstName;
	private String lastName;
	private String middleName;
	private String email;
	private String phoneNumber;
	private PasswordProvisionMode passwordMode;
	private String password;
	private List<Long> roleIds;
	private boolean superUser;
}
