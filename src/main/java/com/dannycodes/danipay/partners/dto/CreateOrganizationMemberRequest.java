package com.dannycodes.danipay.partners.dto;

import com.dannycodes.danipay.partners.entity.OrgMemberRole;
import lombok.Data;

@Data
public class CreateOrganizationMemberRequest {
	private String email;
	private String phoneNumber;
	private String password;
	private String firstName;
	private String lastName;
	private String middleName;
	private OrgMemberRole memberRole;
	private Long supervisorMemberId;
}
