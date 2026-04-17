package com.dannycodes.danipay.wallet.service;

import com.dannycodes.danipay.audit.service.AuditService;
import com.dannycodes.danipay.security.CurrentUser;
import com.dannycodes.danipay.transaction.dto.TransactionResponse;
import com.dannycodes.danipay.transaction.entity.Transaction;
import com.dannycodes.danipay.verification.VerifiedUserGuard;
import com.dannycodes.danipay.wallet.dto.CreateWalletRequest;
import com.dannycodes.danipay.wallet.dto.FundWalletRequest;
import com.dannycodes.danipay.wallet.dto.WalletResponse;
import com.dannycodes.danipay.wallet.entity.Wallet;
import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class WalletAppService {

	private final WalletEngineService walletEngineService;
	private final AuditService auditService;
	private final VerifiedUserGuard verifiedUserGuard;

	@Transactional
	public WalletResponse create(CreateWalletRequest request, HttpServletRequest httpRequest) {
		Long userId = CurrentUser.id();
		Wallet wallet = walletEngineService.createWallet(userId, request.getCurrency());
		BigDecimal ledgerBalance = walletEngineService.getLedgerBalance(wallet.getId());
		auditService.log(userId, "WALLET_CREATE", "Wallet", String.valueOf(wallet.getId()), httpRequest, Map.of(
			"currency", wallet.getCurrency()
		));
		return toWalletResponse(wallet, ledgerBalance);
	}

	@Transactional(readOnly = true)
	public WalletResponse get(Long walletId, HttpServletRequest httpRequest) {
		Long userId = CurrentUser.id();
		Wallet wallet = walletEngineService.getWalletForUser(userId, walletId);
		BigDecimal ledgerBalance = walletEngineService.getLedgerBalance(walletId);
		auditService.log(userId, "WALLET_VIEW", "Wallet", String.valueOf(walletId), httpRequest, Map.of());
		return toWalletResponse(wallet, ledgerBalance);
	}

	@Transactional(readOnly = true)
	public WalletResponse balance(Long walletId, HttpServletRequest httpRequest) {
		Long userId = CurrentUser.id();
		Wallet wallet = walletEngineService.getWalletForUser(userId, walletId);
		BigDecimal ledgerBalance = walletEngineService.getLedgerBalance(walletId);
		auditService.log(userId, "WALLET_BALANCE_VIEW", "Wallet", String.valueOf(walletId), httpRequest, Map.of());
		return toWalletResponse(wallet, ledgerBalance);
	}

	@Transactional
	public WalletResponse me(HttpServletRequest httpRequest) {
		Long userId = CurrentUser.id();
		Long walletId = walletEngineService.resolveWalletForUser(userId, null).getId();
		return get(walletId, httpRequest);
	}

	@Transactional
	public WalletResponse myBalance(HttpServletRequest httpRequest) {
		Long userId = CurrentUser.id();
		Long walletId = walletEngineService.resolveWalletForUser(userId, null).getId();
		return balance(walletId, httpRequest);
	}

	@Transactional
	public TransactionResponse fund(Long walletId, FundWalletRequest request, HttpServletRequest httpRequest) {
		Long userId = CurrentUser.id();
		verifiedUserGuard.requireVerifiedForMoneyOps();
		Transaction tx = walletEngineService.fundWalletForUser(userId, request.getReference(), walletId, request.getAmount(), "Wallet funding");
		auditService.log(userId, "WALLET_FUND", "Transaction", tx.getReference(), httpRequest, Map.of(
			"walletId", walletId,
			"amount", request.getAmount().toPlainString()
		));
		return toTransactionResponse(tx);
	}

	@Transactional
	public TransactionResponse fundSelf(FundWalletRequest request, HttpServletRequest httpRequest) {
		Long userId = CurrentUser.id();
		Long walletId = walletEngineService.resolveWalletForUser(userId, null).getId();
		return fund(walletId, request, httpRequest);
	}

	private WalletResponse toWalletResponse(Wallet wallet, BigDecimal ledgerBalance) {
		return WalletResponse.builder()
			.id(wallet.getId())
			.userId(wallet.getUserId())
			.currency(wallet.getCurrency())
			.balance(wallet.getBalance())
			.ledgerBalance(ledgerBalance)
			.status(wallet.getStatus().name())
			.createdAt(wallet.getCreatedAt())
			.build();
	}

	private TransactionResponse toTransactionResponse(Transaction tx) {
		return TransactionResponse.builder()
			.id(tx.getId())
			.reference(tx.getReference())
			.type(tx.getType().name())
			.status(tx.getStatus().name())
			.amount(tx.getAmount())
			.currency(tx.getCurrency())
			.fromWalletId(tx.getFromWalletId())
			.toWalletId(tx.getToWalletId())
			.narration(tx.getNarration())
			.createdAt(tx.getCreatedAt())
			.build();
	}
}
