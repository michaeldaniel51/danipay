package com.dannycodes.danipay.kyc.dto;

import com.dannycodes.danipay.kyc.entity.KycStatus;
import lombok.Data;

@Data
public class AdminKycStatusUpdateRequest {
	private KycStatus status;
	private String note;
}

