package com.dannycodes.danipay.bills.provider.vtpass;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class VtpassPayRequest {
	@JsonProperty("request_id")
	String requestId;

	@JsonProperty("serviceID")
	String serviceId;

	@JsonProperty("billersCode")
	String billersCode;

	@JsonProperty("variation_code")
	String variationCode;

	String amount;

	String phone;
}
