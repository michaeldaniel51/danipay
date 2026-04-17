package com.dannycodes.danipay.wallet;

import com.dannycodes.danipay.bills.repository.BillPaymentRepository;
import com.dannycodes.danipay.bills.service.AirtimeService;
import com.dannycodes.danipay.bills.entity.PayerType;
import com.dannycodes.danipay.common.web.ConflictException;
import com.dannycodes.danipay.transaction.entity.Transaction;
import com.dannycodes.danipay.transaction.entity.TransactionStatus;
import com.dannycodes.danipay.wallet.entity.Wallet;
import com.dannycodes.danipay.wallet.service.WalletEngineService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class WalletEngineIntegrationTests {

	@Autowired
	private WalletEngineService walletEngineService;

	@Autowired
	private AirtimeService airtimeService;

	@Autowired
	private BillPaymentRepository billPaymentRepository;

	@Test
	void funding_isIdempotent_andLedgerMatches() {
		Wallet wallet = walletEngineService.createWallet(1L, "NGN");

		Transaction t1 = walletEngineService.fundWallet("FUND-1", wallet.getId(), new BigDecimal("1000.00"), "test");
		Assertions.assertEquals(TransactionStatus.SUCCESS, t1.getStatus());

		Wallet reloaded = walletEngineService.getWallet(wallet.getId());
		Assertions.assertEquals(new BigDecimal("1000.00"), reloaded.getBalance());
		Assertions.assertEquals(new BigDecimal("1000.00"), walletEngineService.getLedgerBalance(wallet.getId()));

		Transaction t2 = walletEngineService.fundWallet("FUND-1", wallet.getId(), new BigDecimal("1000.00"), "test");
		Assertions.assertEquals(t1.getId(), t2.getId());
		Assertions.assertEquals(new BigDecimal("1000.00"), walletEngineService.getWallet(wallet.getId()).getBalance());

		Assertions.assertThrows(ConflictException.class,
			() -> walletEngineService.fundWallet("FUND-1", wallet.getId(), new BigDecimal("2000.00"), "test"));
	}

	@Test
	void transfer_isAtomic_andIdempotent() {
		Wallet a = walletEngineService.createWallet(1L, "NGN");
		Wallet b = walletEngineService.createWallet(2L, "NGN");

		walletEngineService.fundWallet("FUND-A", a.getId(), new BigDecimal("500.00"), "test");

		Transaction tx1 = walletEngineService.transfer("TR-1", a.getId(), b.getId(), new BigDecimal("200.00"), "test");
		Assertions.assertEquals(TransactionStatus.SUCCESS, tx1.getStatus());

		Assertions.assertEquals(new BigDecimal("300.00"), walletEngineService.getWallet(a.getId()).getBalance());
		Assertions.assertEquals(new BigDecimal("200.00"), walletEngineService.getWallet(b.getId()).getBalance());

		Transaction tx2 = walletEngineService.transfer("TR-1", a.getId(), b.getId(), new BigDecimal("200.00"), "test");
		Assertions.assertEquals(tx1.getId(), tx2.getId());

		Assertions.assertEquals(new BigDecimal("300.00"), walletEngineService.getLedgerBalance(a.getId()));
		Assertions.assertEquals(new BigDecimal("200.00"), walletEngineService.getLedgerBalance(b.getId()));
	}

	@Test
	void airtime_failure_createsReversal_andDoesNotChangeNetBalance() {
		Wallet wallet = walletEngineService.createWallet(1L, "NGN");
		walletEngineService.fundWallet("FUND-X", wallet.getId(), new BigDecimal("500.00"), "test");

		Assertions.assertThrows(ConflictException.class, () -> airtimeService.purchase(
			1L,
			"AIR-1",
			wallet.getId(),
			"00012345678",
			"MTN",
			new BigDecimal("100.00"),
			PayerType.WALLET,
			null,
			null
		));

		Assertions.assertEquals(new BigDecimal("500.00"), walletEngineService.getWallet(wallet.getId()).getBalance());
		Assertions.assertEquals(new BigDecimal("500.00"), walletEngineService.getLedgerBalance(wallet.getId()));
		Assertions.assertTrue(billPaymentRepository.findByTransactionReference("AIR-1").isPresent());
	}
}
