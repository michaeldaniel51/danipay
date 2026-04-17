package com.dannycodes.danipay.bills.controller;

import com.dannycodes.danipay.bills.dto.BillPaymentResponse;
import com.dannycodes.danipay.bills.dto.DataPurchaseRequest;
import com.dannycodes.danipay.bills.dto.ElectricityPaymentRequest;
import com.dannycodes.danipay.bills.dto.TvPaymentRequest;
import com.dannycodes.danipay.bills.service.BillsAppService;
import com.dannycodes.danipay.common.web.ApiError;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bills")
@RequiredArgsConstructor
@Tag(name = "Bills")
public class BillsController {

	private final BillsAppService billsAppService;

	@PostMapping("/data")
	@Operation(summary = "Purchase data bundle", description = "walletId is optional for self-service.")
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "Purchase result",
			content = @Content(schema = @Schema(implementation = BillPaymentResponse.class))),
		@ApiResponse(responseCode = "409", description = "Purchase failed or blocked",
			content = @Content(schema = @Schema(implementation = ApiError.class)))
	})
	public BillPaymentResponse data(@RequestBody DataPurchaseRequest request, HttpServletRequest httpRequest) {
		return billsAppService.data(request, httpRequest);
	}

	@PostMapping("/electricity")
	@Operation(summary = "Pay electricity bill", description = "walletId is optional for self-service.")
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "Purchase result",
			content = @Content(schema = @Schema(implementation = BillPaymentResponse.class))),
		@ApiResponse(responseCode = "409", description = "Purchase failed or blocked",
			content = @Content(schema = @Schema(implementation = ApiError.class)))
	})
	public BillPaymentResponse electricity(@RequestBody ElectricityPaymentRequest request, HttpServletRequest httpRequest) {
		return billsAppService.electricity(request, httpRequest);
	}

	@PostMapping("/tv")
	@Operation(summary = "Pay TV subscription", description = "walletId is optional for self-service.")
	@ApiResponses(value = {
		@ApiResponse(responseCode = "200", description = "Purchase result",
			content = @Content(schema = @Schema(implementation = BillPaymentResponse.class))),
		@ApiResponse(responseCode = "409", description = "Purchase failed or blocked",
			content = @Content(schema = @Schema(implementation = ApiError.class)))
	})
	public BillPaymentResponse tv(@RequestBody TvPaymentRequest request, HttpServletRequest httpRequest) {
		return billsAppService.tv(request, httpRequest);
	}
}
