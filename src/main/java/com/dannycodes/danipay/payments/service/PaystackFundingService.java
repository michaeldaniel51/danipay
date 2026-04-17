package com.dannycodes.danipay.payments.service;

import com.dannycodes.danipay.auth.service.ActorAccountService;
import com.dannycodes.danipay.common.money.MoneyRules;
import com.dannycodes.danipay.common.web.ConflictException;
import com.dannycodes.danipay.common.web.NotFoundException;
import com.dannycodes.danipay.payments.entity.FundingAttempt;
import com.dannycodes.danipay.payments.entity.PaymentProvider;
import com.dannycodes.danipay.payments.entity.PaymentStatus;
import com.dannycodes.danipay.payments.paystack.PaystackClient;
import com.dannycodes.danipay.payments.paystack.PaystackInitializeRequest;
import com.dannycodes.danipay.payments.paystack.PaystackInitializeResponse;
import com.dannycodes.danipay.payments.paystack.PaystackVerifyResponse;
import com.dannycodes.danipay.payments.repository.FundingAttemptRepository;
import com.dannycodes.danipay.transaction.entity.Transaction;
import com.dannycodes.danipay.wallet.entity.Wallet;
import com.dannycodes.danipay.wallet.service.WalletEngineService;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PaystackFundingService {

	private final PaystackClient paystackClient;
	private final FundingAttemptRepository fundingAttemptRepository;
	private final WalletEngineService walletEngineService;
	private final ActorAccountService actorAccountService;

	@Transactional
	public PaystackInitializeResponse initialize(Long userId, Long walletId, BigDecimal amount, String callbackUrl) {
		MoneyRules.requirePositive(amount, "amount");

		Wallet wallet = walletEngineService.getWalletForUser(userId, walletId);
		ActorAccountService.ActorAccount actor = actorAccountService.get(userId);

		String reference = "FUND-" + UUID.randomUUID();

		FundingAttempt attempt = FundingAttempt.builder()
			.reference(reference)
			.provider(PaymentProvider.PAYSTACK)
			.status(PaymentStatus.INITIATED)
			.userId(userId)
			.walletId(wallet.getId())
			.amount(amount)
			.currency(wallet.getCurrency())
			.build();
		fundingAttemptRepository.save(attempt);

		long amountKobo = amount.movePointRight(2).longValueExact();
		PaystackInitializeResponse response = paystackClient.initialize(PaystackInitializeRequest.builder()
			.email(actor.email())
			.amount(amountKobo)
			.reference(reference)
			.callbackUrl(callbackUrl)
			.build());

		if (response == null || !response.isStatus() || response.getData() == null) {
			attempt.setStatus(PaymentStatus.FAILED);
			fundingAttemptRepository.save(attempt);
			throw new ConflictException("Paystack initialization failed");
		}

		return response;
	}

	@Transactional
	public Transaction verifyAndCredit(Long userId, String reference) {
		FundingAttempt attempt = fundingAttemptRepository.findByReference(reference)
			.orElseThrow(() -> new NotFoundException("Funding reference not found: " + reference));

		if (!attempt.getUserId().equals(userId)) {
			throw new NotFoundException("Funding reference not found: " + reference);
		}

		return verifyAndCreditInternal(attempt);
	}

	@Transactional
	public Transaction verifyAndCreditFromWebhook(String reference) {
		FundingAttempt attempt = fundingAttemptRepository.findByReference(reference)
			.orElseThrow(() -> new NotFoundException("Funding reference not found: " + reference));
		return verifyAndCreditInternal(attempt);
	}

	private Transaction verifyAndCreditInternal(FundingAttempt attempt) {
		if (attempt.getStatus() == PaymentStatus.VERIFIED) {
			return walletEngineService.getByReference(attempt.getReference());
		}
		if (attempt.getStatus() == PaymentStatus.FAILED) {
			throw new ConflictException("Funding already failed");
		}

		PaystackVerifyResponse verify = paystackClient.verify(attempt.getReference());
		if (verify == null || !verify.isStatus() || verify.getData() == null) {
			throw new ConflictException("Paystack verification failed");
		}

		boolean success = "success".equalsIgnoreCase(verify.getData().getStatus());
		long amountKobo = attempt.getAmount().movePointRight(2).longValueExact();
		boolean amountMatches = verify.getData().getAmount() == amountKobo;
		boolean currencyMatches = attempt.getCurrency().equalsIgnoreCase(verify.getData().getCurrency());

		if (!success || !amountMatches || !currencyMatches) {
			attempt.setStatus(PaymentStatus.FAILED);
			attempt.setProviderTransactionId(verify.getData().getId());
			fundingAttemptRepository.save(attempt);
			throw new ConflictException("Payment not successful");
		}

		Transaction tx = walletEngineService.fundWallet(attempt.getReference(), attempt.getWalletId(), attempt.getAmount(),
			"Paystack funding");
		attempt.setStatus(PaymentStatus.VERIFIED);
		attempt.setProviderTransactionId(verify.getData().getId());
		fundingAttemptRepository.save(attempt);
		return tx;
	}

	public Instant estimateExpiry() {
		return Instant.now().plus(30, ChronoUnit.MINUTES);
	}
}
