package com.dannycodes.danipay.wallet.service;

import com.dannycodes.danipay.common.money.MoneyRules;
import com.dannycodes.danipay.common.web.ConflictException;
import com.dannycodes.danipay.common.web.NotFoundException;
import com.dannycodes.danipay.compliance.entity.CustomerProfile;
import com.dannycodes.danipay.compliance.entity.KycTier;
import com.dannycodes.danipay.compliance.limits.LimitsService;
import com.dannycodes.danipay.compliance.limits.TierLimits;
import com.dannycodes.danipay.compliance.repository.CustomerProfileRepository;
import com.dannycodes.danipay.ledger.entity.LedgerEntry;
import com.dannycodes.danipay.ledger.entity.LedgerEntryType;
import com.dannycodes.danipay.ledger.repository.LedgerEntryRepository;
import com.dannycodes.danipay.transaction.entity.Transaction;
import com.dannycodes.danipay.transaction.entity.TransactionStatus;
import com.dannycodes.danipay.transaction.entity.TransactionType;
import com.dannycodes.danipay.transaction.repository.TransactionRepository;
import com.dannycodes.danipay.wallet.entity.Wallet;
import com.dannycodes.danipay.wallet.entity.WalletCategory;
import com.dannycodes.danipay.wallet.entity.WalletStatus;
import com.dannycodes.danipay.wallet.repository.WalletRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class WalletEngineService {

	private final WalletRepository walletRepository;
	private final TransactionRepository transactionRepository;
	private final LedgerEntryRepository ledgerEntryRepository;
	private final CustomerProfileRepository customerProfileRepository;
	private final LimitsService limitsService;

	@Transactional
	public Wallet createWallet(Long userId, String currency) {
		return getOrCreateWallet(userId, currency, WalletCategory.CUSTOMER);
	}

	@Transactional
	public Wallet createAgentWallet(Long userId, String currency) {
		return getOrCreateWallet(userId, currency, WalletCategory.AGENT);
	}

	private Wallet getOrCreateWallet(Long userId, String currency, WalletCategory category) {
		if (userId == null) {
			throw new IllegalArgumentException("userId is required");
		}
		if (currency == null || currency.isBlank()) {
			throw new IllegalArgumentException("currency is required");
		}

		return walletRepository.findByUserIdAndCurrencyAndCategory(userId, currency.toUpperCase(), category)
			.orElseGet(() -> walletRepository.save(Wallet.builder()
				.userId(userId)
				.currency(currency.toUpperCase())
				.category(category)
				.balance(new BigDecimal("0.00"))
				.status(WalletStatus.ACTIVE)
				.build()));
	}

	@Transactional(readOnly = true)
	public Wallet getWallet(Long walletId) {
		return walletRepository.findById(walletId)
			.orElseThrow(() -> new NotFoundException("Wallet not found: " + walletId));
	}

	@Transactional(readOnly = true)
	public Wallet getWalletForUser(Long userId, Long walletId) {
		Wallet wallet = getWallet(walletId);
		if (!wallet.getUserId().equals(userId)) {
			throw new NotFoundException("Wallet not found: " + walletId);
		}
		return wallet;
	}

	@Transactional
	public Wallet resolveWalletForUser(Long userId, Long walletId) {
		if (walletId != null) {
			return getWalletForUser(userId, walletId);
		}
		return createWallet(userId, "NGN");
	}

	@Transactional(readOnly = true)
	public BigDecimal getLedgerBalance(Long walletId) {
		return ledgerEntryRepository.calculateLedgerBalance(walletId);
	}

	@Transactional(readOnly = true)
	public Transaction getByReference(String reference) {
		return transactionRepository.findByReference(reference)
			.orElseThrow(() -> new NotFoundException("Transaction not found: " + reference));
	}

	@Transactional(readOnly = true)
	public Transaction getByReferenceForUser(Long userId, String reference) {
		Transaction tx = getByReference(reference);
		boolean allowed = false;
		if (tx.getFromWalletId() != null) {
			allowed = walletRepository.existsByIdAndUserId(tx.getFromWalletId(), userId);
		}
		if (!allowed && tx.getToWalletId() != null) {
			allowed = walletRepository.existsByIdAndUserId(tx.getToWalletId(), userId);
		}
		if (!allowed) {
			throw new NotFoundException("Transaction not found: " + reference);
		}
		return tx;
	}

	@Transactional
	public Transaction fundWallet(String reference, Long walletId, BigDecimal amount, String narration) {
		return fundWalletInternal(null, reference, walletId, amount, narration);
	}

	@Transactional
	public Transaction fundWalletForUser(Long userId, String reference, Long walletId, BigDecimal amount, String narration) {
		return fundWalletInternal(userId, reference, walletId, amount, narration);
	}

	private Transaction fundWalletInternal(Long expectedUserId, String reference, Long walletId, BigDecimal amount, String narration) {
		MoneyRules.requirePositive(amount, "amount");
		requireReference(reference);

		Transaction existing = transactionRepository.findByReference(reference).orElse(null);
		if (existing != null) {
			assertCompatible(existing, TransactionType.FUNDING, null, walletId, amount);
			return existing;
		}

		Wallet wallet = walletRepository.findByIdForUpdate(walletId)
			.orElseThrow(() -> new NotFoundException("Wallet not found: " + walletId));
		if (expectedUserId != null && !wallet.getUserId().equals(expectedUserId)) {
			throw new NotFoundException("Wallet not found: " + walletId);
		}
		requireActive(wallet);

		enforceLimitsBeforeCredit(wallet, amount);

		Transaction tx = Transaction.builder()
			.reference(reference)
			.type(TransactionType.FUNDING)
			.status(TransactionStatus.PENDING)
			.amount(amount)
			.currency(wallet.getCurrency())
			.toWalletId(wallet.getId())
			.narration(narration)
			.build();

		tx = saveIdempotent(tx);

		LedgerEntry credit = LedgerEntry.builder()
			.transaction(tx)
			.wallet(wallet)
			.entryType(LedgerEntryType.CREDIT)
			.amount(amount)
			.currency(wallet.getCurrency())
			.build();

		ledgerEntryRepository.save(credit);
		wallet.setBalance(wallet.getBalance().add(amount));
		walletRepository.save(wallet);

		tx.setStatus(TransactionStatus.SUCCESS);
		return transactionRepository.save(tx);
	}

	@Transactional
	public Transaction transfer(String reference, Long fromWalletId, Long toWalletId, BigDecimal amount, String narration) {
		return transferInternal(null, reference, fromWalletId, toWalletId, amount, narration);
	}

	@Transactional
	public Transaction transferForUser(Long userId, String reference, Long fromWalletId, Long toWalletId, BigDecimal amount,
		String narration) {
		return transferInternal(userId, reference, fromWalletId, toWalletId, amount, narration);
	}

	private Transaction transferInternal(Long expectedSenderUserId, String reference, Long fromWalletId, Long toWalletId,
		BigDecimal amount, String narration) {
		MoneyRules.requirePositive(amount, "amount");
		requireReference(reference);

		if (fromWalletId == null || toWalletId == null) {
			throw new IllegalArgumentException("fromWalletId and toWalletId are required");
		}
		if (fromWalletId.equals(toWalletId)) {
			throw new IllegalArgumentException("Cannot transfer to the same wallet");
		}

		Transaction existing = transactionRepository.findByReference(reference).orElse(null);
		if (existing != null) {
			assertCompatible(existing, TransactionType.TRANSFER, fromWalletId, toWalletId, amount);
			return existing;
		}

		Long firstId = Math.min(fromWalletId, toWalletId);
		Long secondId = Math.max(fromWalletId, toWalletId);

		Wallet first = walletRepository.findByIdForUpdate(firstId)
			.orElseThrow(() -> new NotFoundException("Wallet not found: " + firstId));
		Wallet second = walletRepository.findByIdForUpdate(secondId)
			.orElseThrow(() -> new NotFoundException("Wallet not found: " + secondId));

		Wallet sender = first.getId().equals(fromWalletId) ? first : second;
		Wallet receiver = first.getId().equals(toWalletId) ? first : second;

		if (expectedSenderUserId != null && !sender.getUserId().equals(expectedSenderUserId)) {
			throw new NotFoundException("Wallet not found: " + fromWalletId);
		}
		requireActive(sender);
		requireActive(receiver);

		if (!sender.getCurrency().equals(receiver.getCurrency())) {
			throw new IllegalArgumentException("Currency mismatch between wallets");
		}
		if (sender.getBalance().compareTo(amount) < 0) {
			throw new ConflictException("Insufficient balance");
		}

		enforceLimitsBeforeDebit(sender, amount);
		enforceLimitsBeforeCredit(receiver, amount);

		Transaction tx = Transaction.builder()
			.reference(reference)
			.type(TransactionType.TRANSFER)
			.status(TransactionStatus.PENDING)
			.amount(amount)
			.currency(sender.getCurrency())
			.fromWalletId(sender.getId())
			.toWalletId(receiver.getId())
			.narration(narration)
			.build();

		tx = saveIdempotent(tx);

		LedgerEntry debit = LedgerEntry.builder()
			.transaction(tx)
			.wallet(sender)
			.entryType(LedgerEntryType.DEBIT)
			.amount(amount)
			.currency(sender.getCurrency())
			.build();

		LedgerEntry credit = LedgerEntry.builder()
			.transaction(tx)
			.wallet(receiver)
			.entryType(LedgerEntryType.CREDIT)
			.amount(amount)
			.currency(receiver.getCurrency())
			.build();

		ledgerEntryRepository.saveAll(List.of(debit, credit));

		sender.setBalance(sender.getBalance().subtract(amount));
		receiver.setBalance(receiver.getBalance().add(amount));
		walletRepository.saveAll(List.of(sender, receiver));

		tx.setStatus(TransactionStatus.SUCCESS);
		return transactionRepository.save(tx);
	}

	@Transactional
	public Transaction debitForBillPayment(String reference, Long walletId, BigDecimal amount, String narration) {
		return debitForBillPaymentInternal(null, reference, walletId, amount, narration);
	}

	@Transactional
	public Transaction debitForBillPaymentForUser(Long userId, String reference, Long walletId, BigDecimal amount, String narration) {
		return debitForBillPaymentInternal(userId, reference, walletId, amount, narration);
	}

	private Transaction debitForBillPaymentInternal(Long expectedUserId, String reference, Long walletId, BigDecimal amount,
		String narration) {
		MoneyRules.requirePositive(amount, "amount");
		requireReference(reference);

		Transaction existing = transactionRepository.findByReference(reference).orElse(null);
		if (existing != null) {
			assertCompatible(existing, TransactionType.BILL_PAYMENT, walletId, null, amount);
			return existing;
		}

		Wallet wallet = walletRepository.findByIdForUpdate(walletId)
			.orElseThrow(() -> new NotFoundException("Wallet not found: " + walletId));
		if (expectedUserId != null && !wallet.getUserId().equals(expectedUserId)) {
			throw new NotFoundException("Wallet not found: " + walletId);
		}
		requireActive(wallet);

		if (wallet.getBalance().compareTo(amount) < 0) {
			throw new ConflictException("Insufficient balance");
		}

		enforceLimitsBeforeDebit(wallet, amount);

		Transaction tx = Transaction.builder()
			.reference(reference)
			.type(TransactionType.BILL_PAYMENT)
			.status(TransactionStatus.PENDING)
			.amount(amount)
			.currency(wallet.getCurrency())
			.fromWalletId(wallet.getId())
			.narration(narration)
			.build();

		tx = saveIdempotent(tx);

		LedgerEntry debit = LedgerEntry.builder()
			.transaction(tx)
			.wallet(wallet)
			.entryType(LedgerEntryType.DEBIT)
			.amount(amount)
			.currency(wallet.getCurrency())
			.build();

		ledgerEntryRepository.save(debit);
		wallet.setBalance(wallet.getBalance().subtract(amount));
		walletRepository.save(wallet);

		return tx;
	}

	private void enforceLimitsBeforeDebit(Wallet wallet, BigDecimal amount) {
		KycTier tier = getTier(wallet.getUserId());
		TierLimits limits = limitsService.limitsFor(tier);
		if (amount.compareTo(limits.getPerTransactionLimit()) > 0) {
			throw new ConflictException("Per-transaction limit exceeded for " + tier);
		}

		Instant[] window = todayWindow();
		BigDecimal outflowToday = transactionRepository.sumOutflow(wallet.getId(), TransactionStatus.SUCCESS,
			Arrays.asList(TransactionType.TRANSFER, TransactionType.BILL_PAYMENT), window[0], window[1]);
		if (outflowToday.add(amount).compareTo(limits.getDailyOutflowLimit()) > 0) {
			throw new ConflictException("Daily outflow limit exceeded for " + tier);
		}
	}

	private void enforceLimitsBeforeCredit(Wallet wallet, BigDecimal amount) {
		KycTier tier = getTier(wallet.getUserId());
		TierLimits limits = limitsService.limitsFor(tier);
		if (amount.compareTo(limits.getPerTransactionLimit()) > 0) {
			throw new ConflictException("Per-transaction limit exceeded for " + tier);
		}

		Instant[] window = todayWindow();
		BigDecimal inflowToday = transactionRepository.sumInflow(wallet.getId(), TransactionStatus.SUCCESS,
			Arrays.asList(TransactionType.FUNDING, TransactionType.TRANSFER), window[0], window[1]);
		if (inflowToday.add(amount).compareTo(limits.getDailyInflowLimit()) > 0) {
			throw new ConflictException("Daily inflow limit exceeded for " + tier);
		}

		if (wallet.getBalance().add(amount).compareTo(limits.getBalanceLimit()) > 0) {
			throw new ConflictException("Balance limit exceeded for " + tier);
		}
	}

	private KycTier getTier(Long userId) {
		CustomerProfile profile = customerProfileRepository.findBySubjectId(userId).orElse(null);
		return profile == null ? KycTier.TIER_0 : profile.getTier();
	}

	private Instant[] todayWindow() {
		ZoneId zone = ZoneId.systemDefault();
		LocalDate today = LocalDate.now(zone);
		Instant start = today.atStartOfDay(zone).toInstant();
		Instant end = today.plusDays(1).atStartOfDay(zone).toInstant();
		return new Instant[]{start, end};
	}

	@Transactional
	public Transaction creditReversal(String reference, Long walletId, BigDecimal amount, String currency, String narration) {
		MoneyRules.requirePositive(amount, "amount");
		requireReference(reference);

		Transaction existing = transactionRepository.findByReference(reference).orElse(null);
		if (existing != null) {
			assertCompatible(existing, TransactionType.REVERSAL, null, walletId, amount);
			return existing;
		}

		Wallet wallet = walletRepository.findByIdForUpdate(walletId)
			.orElseThrow(() -> new NotFoundException("Wallet not found: " + walletId));
		requireActive(wallet);

		if (currency != null && !currency.isBlank() && !wallet.getCurrency().equals(currency.toUpperCase())) {
			throw new IllegalArgumentException("currency mismatch");
		}

		Transaction tx = Transaction.builder()
			.reference(reference)
			.type(TransactionType.REVERSAL)
			.status(TransactionStatus.SUCCESS)
			.amount(amount)
			.currency(wallet.getCurrency())
			.toWalletId(wallet.getId())
			.narration(narration)
			.build();

		tx = saveIdempotent(tx);

		LedgerEntry credit = LedgerEntry.builder()
			.transaction(tx)
			.wallet(wallet)
			.entryType(LedgerEntryType.CREDIT)
			.amount(amount)
			.currency(wallet.getCurrency())
			.build();

		ledgerEntryRepository.save(credit);
		wallet.setBalance(wallet.getBalance().add(amount));
		walletRepository.save(wallet);

		return tx;
	}

	@Transactional
	public Transaction updateStatus(String reference, TransactionStatus status) {
		requireReference(reference);
		Transaction tx = getByReference(reference);
		tx.setStatus(status);
		return transactionRepository.save(tx);
	}

	private void requireReference(String reference) {
		if (reference == null || reference.isBlank()) {
			throw new IllegalArgumentException("reference is required");
		}
		if (reference.length() > 64) {
			throw new IllegalArgumentException("reference must be <= 64 characters");
		}
	}

	private void requireActive(Wallet wallet) {
		if (wallet.getStatus() != WalletStatus.ACTIVE) {
			throw new ConflictException("Wallet is not active: " + wallet.getId());
		}
	}

	private Transaction saveIdempotent(Transaction tx) {
		try {
			return transactionRepository.saveAndFlush(tx);
		} catch (DataIntegrityViolationException e) {
			Transaction existing = transactionRepository.findByReference(tx.getReference()).orElse(null);
			if (existing == null) {
				throw e;
			}
			assertCompatible(existing, tx.getType(), tx.getFromWalletId(), tx.getToWalletId(), tx.getAmount());
			return existing;
		}
	}

	private void assertCompatible(Transaction existing, TransactionType type, Long fromWalletId, Long toWalletId,
		BigDecimal amount) {
		if (existing.getType() != type) {
			throw new ConflictException("reference already used for a different transaction type");
		}
		if (!nullSafeEquals(existing.getFromWalletId(), fromWalletId)
			|| !nullSafeEquals(existing.getToWalletId(), toWalletId)
			|| existing.getAmount().compareTo(amount) != 0) {
			throw new ConflictException("reference already used with different parameters");
		}
	}

	private boolean nullSafeEquals(Object a, Object b) {
		return a == null ? b == null : a.equals(b);
	}
}
