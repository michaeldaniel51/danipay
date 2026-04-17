package com.dannycodes.danipay.wallet.service;

import com.dannycodes.danipay.common.web.NotFoundException;
import com.dannycodes.danipay.wallet.entity.Wallet;
import com.dannycodes.danipay.wallet.entity.WalletStatus;
import com.dannycodes.danipay.wallet.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminWalletAdminService {

	private final WalletRepository walletRepository;

	@Transactional
	public Wallet updateStatus(Long walletId, WalletStatus status) {
		if (walletId == null) {
			throw new IllegalArgumentException("walletId is required");
		}
		if (status == null) {
			throw new IllegalArgumentException("status is required");
		}
		Wallet wallet = walletRepository.findById(walletId).orElseThrow(() -> new NotFoundException("Wallet not found: " + walletId));
		wallet.setStatus(status);
		return walletRepository.save(wallet);
	}
}

