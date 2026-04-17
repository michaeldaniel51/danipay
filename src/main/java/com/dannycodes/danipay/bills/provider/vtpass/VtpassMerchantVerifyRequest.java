package com.dannycodes.danipay.bills.provider.vtpass;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class VtpassMerchantVerifyRequest {
	@JsonProperty("serviceID")
	String serviceId;
	@JsonProperty("billersCode")
	String billersCode;
	String type;
}

