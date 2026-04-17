package com.dannycodes.danipay.transfer.controller;

import com.dannycodes.danipay.common.web.ApiError;
import com.dannycodes.danipay.transaction.dto.TransactionResponse;
import com.dannycodes.danipay.transfer.dto.TransferRequest;
import com.dannycodes.danipay.transfer.service.TransferAppService;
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
@RequestMapping("/api/transfers")
@RequiredArgsConstructor
@Tag(name = "Transfers")
public class TransferController {

	private final TransferAppService transferAppService;

	@PostMapping
	@Operation(summary = "Transfer between wallets", description = "If fromWalletId is omitted, current user's default wallet is used.")
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "Transfer created",
			content = @Content(schema = @Schema(implementation = TransactionResponse.class))),
		@ApiResponse(responseCode = "409", description = "Insufficient balance or limits exceeded",
			content = @Content(schema = @Schema(implementation = ApiError.class)))
	})
	public TransactionResponse transfer(@RequestBody TransferRequest request, HttpServletRequest httpRequest) {
		return transferAppService.transfer(request, httpRequest);
	}

	@GetMapping("/{reference}")
	@Operation(summary = "Get transfer by reference")
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "Transfer details",
			content = @Content(schema = @Schema(implementation = TransactionResponse.class))),
		@ApiResponse(responseCode = "404", description = "Transfer not found",
			content = @Content(schema = @Schema(implementation = ApiError.class)))
	})
	public TransactionResponse getByReference(@PathVariable String reference, HttpServletRequest httpRequest) {
		return transferAppService.getByReference(reference, httpRequest);
	}
}
