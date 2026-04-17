package com.dannycodes.danipay.bills.provider;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class VtuResult {
	boolean success;
	String providerReference;
	String message;
}

