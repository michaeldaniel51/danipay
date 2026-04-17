package com.dannycodes.danipay.bills.provider;

public interface BillsCustomerVerifier {
	CustomerVerificationResult verify(String serviceId, String customerId, String type);

	record CustomerVerificationResult(boolean success, String customerName, String customerAddress, String message) {
	}
}

