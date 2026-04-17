package com.dannycodes.danipay.bills.provider;

import com.dannycodes.danipay.bills.provider.vtpass.VtpassClient;
import com.dannycodes.danipay.bills.provider.vtpass.VtpassMerchantVerifyResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "danipay.bills.provider", havingValue = "vtpass")
public class VtpassBillsCustomerVerifier implements BillsCustomerVerifier {

	private final VtpassClient vtpassClient;

	@Override
	public CustomerVerificationResult verify(String serviceId, String customerId, String type) {
		VtpassMerchantVerifyResponse res = vtpassClient.merchantVerify(serviceId, customerId, type);
		if (res == null) {
			return new CustomerVerificationResult(false, null, null, "Empty verification response");
		}
		String name = res.getContent() == null ? null : res.getContent().getCustomer_Name();
		String address = res.getContent() == null ? null : res.getContent().getCustomer_Address();
		String message = res.getResponseDescription();
		if (res.getContent() != null && res.getContent().getMessage() != null && !res.getContent().getMessage().isBlank()) {
			message = res.getContent().getMessage();
		}
		boolean success = name != null && !name.isBlank();
		return new CustomerVerificationResult(success, name, address, message);
	}
}

