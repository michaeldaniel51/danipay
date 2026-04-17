package com.dannycodes.danipay.bills.controller;

import com.dannycodes.danipay.bills.dto.BillsCategoryResponse;
import com.dannycodes.danipay.bills.dto.BillsServiceResponse;
import com.dannycodes.danipay.bills.dto.BillsVariationResponse;
import com.dannycodes.danipay.bills.dto.BillsVerifyCustomerRequest;
import com.dannycodes.danipay.bills.dto.BillsVerifyCustomerResponse;
import com.dannycodes.danipay.bills.service.BillsCatalogAppService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bills/catalog")
@RequiredArgsConstructor
public class BillsCatalogController {

	private final BillsCatalogAppService billsCatalogAppService;

	@GetMapping("/categories")
	public List<BillsCategoryResponse> categories(HttpServletRequest httpRequest) {
		return billsCatalogAppService.categories(httpRequest);
	}

	@GetMapping("/services")
	public List<BillsServiceResponse> services(@RequestParam String identifier, HttpServletRequest httpRequest) {
		return billsCatalogAppService.services(identifier, httpRequest);
	}

	@GetMapping("/variations/{serviceId}")
	public List<BillsVariationResponse> variations(@PathVariable String serviceId, HttpServletRequest httpRequest) {
		return billsCatalogAppService.variations(serviceId, httpRequest);
	}

	@PostMapping("/verify-customer")
	public BillsVerifyCustomerResponse verifyCustomer(@RequestBody BillsVerifyCustomerRequest request, HttpServletRequest httpRequest) {
		return billsCatalogAppService.verifyCustomer(request, httpRequest);
	}
}
