package com.dannycodes.danipay.agents.service;

import com.dannycodes.danipay.common.web.NotFoundException;
import com.dannycodes.danipay.wallet.entity.Wallet;
import com.dannycodes.danipay.wallet.entity.WalletCategory;
import com.dannycodes.danipay.wallet.repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AgentWalletGuard {

	private final WalletRepository walletRepository;

	public Wallet requireAgentWallet(Long agentUserId, Long walletId) {
		Wallet wallet = walletRepository.findById(walletId)
			.orElseThrow(() -> new NotFoundException("Wallet not found: " + walletId));
		if (!wallet.getUserId().equals(agentUserId) || wallet.getCategory() != WalletCategory.AGENT) {
			throw new NotFoundException("Agent wallet not found: " + walletId);
		}
		return wallet;
	}
}

