package com.dannycodes.danipay.bills.service;

import com.dannycodes.danipay.audit.service.AuditService;
import com.dannycodes.danipay.bills.dto.BillsCategoryResponse;
import com.dannycodes.danipay.bills.dto.BillsServiceResponse;
import com.dannycodes.danipay.bills.dto.BillsVariationResponse;
import com.dannycodes.danipay.bills.dto.BillsVerifyCustomerRequest;
import com.dannycodes.danipay.bills.dto.BillsVerifyCustomerResponse;
import com.dannycodes.danipay.bills.provider.vtpass.VtpassClient;
import com.dannycodes.danipay.bills.provider.vtpass.VtpassMerchantVerifyResponse;
import com.dannycodes.danipay.bills.provider.vtpass.VtpassServiceCategoriesResponse;
import com.dannycodes.danipay.bills.provider.vtpass.VtpassServiceVariationsResponse;
import com.dannycodes.danipay.bills.provider.vtpass.VtpassServicesResponse;
import com.dannycodes.danipay.common.web.BadRequestException;
import com.dannycodes.danipay.security.CurrentUser;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BillsCatalogAppService {

	private final ObjectProvider<VtpassClient> vtpassClientProvider;
	private final AuditService auditService;

	public List<BillsCategoryResponse> categories(HttpServletRequest httpRequest) {
		Long userId = CurrentUser.id();
		VtpassClient client = requireVtpass();
		VtpassServiceCategoriesResponse res = client.categories();
		auditService.log(userId, "BILLS_CATALOG_CATEGORIES", "VTpass", null, httpRequest, Map.of());
		if (res == null || res.getContent() == null || res.getContent().getCategories() == null) {
			return Collections.emptyList();
		}
		return res.getContent().getCategories().stream()
			.map(c -> BillsCategoryResponse.builder().identifier(c.getIdentifier()).name(c.getName()).build())
			.toList();
	}

	public List<BillsServiceResponse> services(String identifier, HttpServletRequest httpRequest) {
		Long userId = CurrentUser.id();
		VtpassClient client = requireVtpass();
		VtpassServicesResponse res = client.services(identifier);
		auditService.log(userId, "BILLS_CATALOG_SERVICES", "VTpass", null, httpRequest, Map.of("identifier", identifier));
		if (res == null || res.getContent() == null || res.getContent().getServices() == null) {
			return Collections.emptyList();
		}
		return res.getContent().getServices().stream()
			.map(s -> BillsServiceResponse.builder().serviceId(s.getServiceId()).name(s.getName()).identifier(s.getIdentifier()).build())
			.toList();
	}

	public List<BillsVariationResponse> variations(String serviceId, HttpServletRequest httpRequest) {
		Long userId = CurrentUser.id();
		VtpassClient client = requireVtpass();
		VtpassServiceVariationsResponse res = client.variations(serviceId);
		auditService.log(userId, "BILLS_CATALOG_VARIATIONS", "VTpass", serviceId, httpRequest, Map.of());
		if (res == null || res.getContent() == null || res.getContent().getVariations() == null) {
			return Collections.emptyList();
		}
		return res.getContent().getVariations().stream()
			.map(v -> BillsVariationResponse.builder().name(v.getName()).variationCode(v.getVariationCode()).amount(v.getAmount()).build())
			.toList();
	}

	public BillsVerifyCustomerResponse verifyCustomer(BillsVerifyCustomerRequest request, HttpServletRequest httpRequest) {
		Long userId = CurrentUser.id();
		VtpassClient client = requireVtpass();
		if (request.getServiceId() == null || request.getServiceId().isBlank()) {
			throw new BadRequestException("serviceId is required");
		}
		if (request.getCustomerId() == null || request.getCustomerId().isBlank()) {
			throw new BadRequestException("customerId is required");
		}

		VtpassMerchantVerifyResponse res = client.merchantVerify(request.getServiceId(), request.getCustomerId(), request.getType());
		auditService.log(userId, "BILLS_VERIFY_CUSTOMER", "VTpass", request.getServiceId(), httpRequest, Map.of(
			"type", request.getType()
		));
		if (res == null) {
			return BillsVerifyCustomerResponse.builder().success(false).message("Empty response").build();
		}

		String message = res.getResponseDescription();
		String name = res.getContent() == null ? null : res.getContent().getCustomer_Name();
		String address = res.getContent() == null ? null : res.getContent().getCustomer_Address();
		String customerId = res.getContent() == null ? null
			: (res.getContent().getCustomer_ID() != null ? res.getContent().getCustomer_ID() : res.getContent().getMeter_Number());

		boolean success = name != null && !name.isBlank();
		if (res.getContent() != null && res.getContent().getMessage() != null && !res.getContent().getMessage().isBlank()) {
			message = res.getContent().getMessage();
		}

		return BillsVerifyCustomerResponse.builder()
			.success(success)
			.message(message)
			.customerName(name)
			.customerAddress(address)
			.customerId(customerId)
			.build();
	}

	private VtpassClient requireVtpass() {
		VtpassClient client = vtpassClientProvider.getIfAvailable();
		if (client == null) {
			throw new BadRequestException("Catalog is only available when danipay.bills.provider=vtpass");
		}
		return client;
	}
}

