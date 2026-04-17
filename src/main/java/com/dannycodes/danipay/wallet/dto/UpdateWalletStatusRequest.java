package com.dannycodes.danipay.wallet.dto;

import com.dannycodes.danipay.wallet.entity.WalletStatus;
import lombok.Data;

@Data
public class UpdateWalletStatusRequest {
	private WalletStatus status;
}

