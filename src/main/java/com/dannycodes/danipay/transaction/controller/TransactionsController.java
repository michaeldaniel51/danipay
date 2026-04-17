package com.dannycodes.danipay.transaction.controller;

import com.dannycodes.danipay.common.web.ApiError;
import com.dannycodes.danipay.transaction.dto.TransactionResponse;
import com.dannycodes.danipay.transaction.service.TransactionsAppService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
@Tag(name = "Transactions")
public class TransactionsController {

	private final TransactionsAppService transactionsAppService;

	@GetMapping
	@Operation(summary = "List wallet transactions", description = "walletId is optional for self-service.")
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "Page of transactions"),
		@ApiResponse(responseCode = "400", description = "Invalid pagination parameters",
			content = @Content(schema = @Schema(implementation = ApiError.class)))
	})
	public Page<TransactionResponse> list(
		@RequestParam(required = false) Long walletId,
		@RequestParam(defaultValue = "0") int page,
		@RequestParam(defaultValue = "50") int size,
		HttpServletRequest httpRequest
	) {
		return transactionsAppService.list(walletId, page, size, httpRequest);
	}

	@GetMapping("/{reference}")
	@Operation(summary = "Get transaction by reference")
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "Transaction details",
			content = @Content(schema = @Schema(implementation = TransactionResponse.class))),
		@ApiResponse(responseCode = "404", description = "Transaction not found",
			content = @Content(schema = @Schema(implementation = ApiError.class)))
	})
	public TransactionResponse get(@PathVariable String reference, HttpServletRequest httpRequest) {
		return transactionsAppService.get(reference, httpRequest);
	}
}
