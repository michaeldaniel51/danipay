package com.dannycodes.danipay.bills.provider;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "danipay.bills.provider", havingValue = "mock", matchIfMissing = true)
public class MockBillsCustomerVerifier implements BillsCustomerVerifier {
	@Override
	public CustomerVerificationResult verify(String serviceId, String customerId, String type) {
		if (customerId != null && customerId.startsWith("000")) {
			return new CustomerVerificationResult(false, null, null, "Mock verification failed");
		}
		return new CustomerVerificationResult(true, "Mock Customer", null, "Mock verified");
	}
}

