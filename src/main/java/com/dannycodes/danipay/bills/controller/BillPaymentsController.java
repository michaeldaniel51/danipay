package com.dannycodes.danipay.bills.controller;

import com.dannycodes.danipay.bills.dto.BillPaymentResponse;
import com.dannycodes.danipay.bills.service.BillPaymentsAppService;
import com.dannycodes.danipay.common.web.ApiError;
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
@RequestMapping("/api/bills/payments")
@RequiredArgsConstructor
@Tag(name = "Bills")
public class BillPaymentsController {

	private final BillPaymentsAppService billPaymentsAppService;

	@GetMapping
	@Operation(summary = "List bill payments for a wallet")
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "Page of bill payments"),
		@ApiResponse(responseCode = "400", description = "Invalid parameters",
			content = @Content(schema = @Schema(implementation = ApiError.class)))
	})
	public Page<BillPaymentResponse> list(
		@RequestParam Long walletId,
		@RequestParam(defaultValue = "0") int page,
		@RequestParam(defaultValue = "50") int size,
		HttpServletRequest httpRequest
	) {
		return billPaymentsAppService.list(walletId, page, size, httpRequest);
	}

	@GetMapping("/{reference}")
	@Operation(summary = "Get bill payment by reference")
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "Bill payment details",
			content = @Content(schema = @Schema(implementation = BillPaymentResponse.class))),
		@ApiResponse(responseCode = "404", description = "Not found",
			content = @Content(schema = @Schema(implementation = ApiError.class)))
	})
	public BillPaymentResponse get(@PathVariable String reference, HttpServletRequest httpRequest) {
		return billPaymentsAppService.get(reference, httpRequest);
	}
}
