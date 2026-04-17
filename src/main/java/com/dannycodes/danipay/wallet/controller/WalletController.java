package com.dannycodes.danipay.wallet.controller;

import com.dannycodes.danipay.common.web.ApiError;
import com.dannycodes.danipay.transaction.dto.TransactionResponse;
import com.dannycodes.danipay.wallet.dto.CreateWalletRequest;
import com.dannycodes.danipay.wallet.dto.FundWalletRequest;
import com.dannycodes.danipay.wallet.dto.WalletResponse;
import com.dannycodes.danipay.wallet.service.WalletAppService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/wallets")
@RequiredArgsConstructor
@Tag(name = "Wallets")
public class WalletController {

	private final WalletAppService walletAppService;

	@PostMapping
	@Operation(summary = "Create wallet")
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "Wallet created",
			content = @Content(schema = @Schema(implementation = WalletResponse.class))),
		@ApiResponse(responseCode = "400", description = "Validation error",
			content = @Content(schema = @Schema(implementation = ApiError.class)))
	})
	public WalletResponse create(@RequestBody CreateWalletRequest request, HttpServletRequest httpRequest) {
		return walletAppService.create(request, httpRequest);
	}

	@GetMapping("/{walletId}")
	@Operation(summary = "Get wallet by id")
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "Wallet details",
			content = @Content(schema = @Schema(implementation = WalletResponse.class))),
		@ApiResponse(responseCode = "404", description = "Wallet not found",
			content = @Content(schema = @Schema(implementation = ApiError.class)))
	})
	public WalletResponse get(@PathVariable Long walletId, HttpServletRequest httpRequest) {
		return walletAppService.get(walletId, httpRequest);
	}

	@GetMapping("/me")
	@Operation(summary = "Get my default wallet")
	@ApiResponse(responseCode = "200", description = "Wallet details",
		content = @Content(schema = @Schema(implementation = WalletResponse.class)))
	public WalletResponse me(HttpServletRequest httpRequest) {
		return walletAppService.me(httpRequest);
	}

	@GetMapping("/{walletId}/balance")
	@Operation(summary = "Get wallet balance by id")
	@ApiResponse(responseCode = "200", description = "Wallet balance",
		content = @Content(schema = @Schema(implementation = WalletResponse.class)))
	public WalletResponse balance(@PathVariable Long walletId, HttpServletRequest httpRequest) {
		return walletAppService.balance(walletId, httpRequest);
	}

	@GetMapping("/me/balance")
	@Operation(summary = "Get my wallet balance")
	@ApiResponse(responseCode = "200", description = "Wallet balance",
		content = @Content(schema = @Schema(implementation = WalletResponse.class)))
	public WalletResponse myBalance(HttpServletRequest httpRequest) {
		return walletAppService.myBalance(httpRequest);
	}

	@PostMapping("/{walletId}/fund")
	@Operation(summary = "Fund wallet by id")
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "Funding transaction",
			content = @Content(schema = @Schema(implementation = TransactionResponse.class))),
		@ApiResponse(responseCode = "409", description = "Verification/limit/balance constraint",
			content = @Content(schema = @Schema(implementation = ApiError.class)))
	})
	public TransactionResponse fund(@PathVariable Long walletId, @RequestBody FundWalletRequest request,
		HttpServletRequest httpRequest) {
		return walletAppService.fund(walletId, request, httpRequest);
	}

	@PostMapping("/me/fund")
	@Operation(summary = "Fund my default wallet")
	@ApiResponse(responseCode = "200", description = "Funding transaction",
		content = @Content(schema = @Schema(implementation = TransactionResponse.class)))
	public TransactionResponse fundSelf(@RequestBody FundWalletRequest request,
		HttpServletRequest httpRequest) {
		return walletAppService.fundSelf(request, httpRequest);
	}
}
