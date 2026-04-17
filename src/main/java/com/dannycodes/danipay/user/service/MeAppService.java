package com.dannycodes.danipay.user.service;

import com.dannycodes.danipay.auth.service.ActorAccountService;
import com.dannycodes.danipay.audit.service.AuditService;
import com.dannycodes.danipay.kyc.entity.KycRecord;
import com.dannycodes.danipay.kyc.service.KycService;
import com.dannycodes.danipay.security.CurrentUser;
import com.dannycodes.danipay.user.dto.MeResponse;
import com.dannycodes.danipay.user.dto.MyAuthoritiesResponse;
import com.dannycodes.danipay.wallet.entity.Wallet;
import com.dannycodes.danipay.wallet.service.WalletEngineService;
import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MeAppService {

	private final ActorAccountService actorAccountService;
	private final KycService kycService;
	private final WalletEngineService walletEngineService;
	private final AuditService auditService;

	public MeResponse me(HttpServletRequest httpRequest) {
		Long userId = CurrentUser.id();

		ActorAccountService.ActorAccount actor = actorAccountService.get(userId);

		KycRecord kyc = kycService.getForUser(userId);
		String kycStatus = (kyc == null) ? "NOT_SUBMITTED" : kyc.getStatus().name();

		Wallet wallet = actor.isAgent()
			? walletEngineService.createAgentWallet(userId, "NGN")
			: walletEngineService.createWallet(userId, "NGN");
		BigDecimal ledgerBalance = walletEngineService.getLedgerBalance(wallet.getId());

		auditService.log(userId, "ME_VIEW", actor.entityType(), String.valueOf(actor.entityId()), httpRequest, Map.of(
			"walletId", wallet.getId(),
			"kycStatus", kycStatus
		));

		return MeResponse.builder()
			.userId(actor.subjectId())
			.email(actor.email())
			.phoneNumber(actor.phoneNumber())
			.firstName(actor.firstName())
			.lastName(actor.lastName())
			.middleName(actor.middleName())
			.createdAt(actor.createdAt())
			.kycStatus(kycStatus)
			.bvnLast4(kyc == null ? null : kyc.getBvnLast4())
			.ninLast4(kyc == null ? null : kyc.getNinLast4())
			.passportLast4(kyc == null ? null : kyc.getPassportLast4())
			.walletId(wallet.getId())
			.currency(wallet.getCurrency())
			.balance(wallet.getBalance())
			.ledgerBalance(ledgerBalance)
			.build();
	}

	public MyAuthoritiesResponse authorities() {
		var auth = SecurityContextHolder.getContext().getAuthentication();
		List<String> authorities = (auth == null || auth.getAuthorities() == null)
			? List.of()
			: auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).sorted().toList();
		return MyAuthoritiesResponse.builder().authorities(authorities).build();
	}
}
