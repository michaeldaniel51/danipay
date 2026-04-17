package com.dannycodes.danipay.bills.provider.vtpass;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class VtpassMerchantVerifyResponse {
	@JsonProperty("response_description")
	private String responseDescription;
	private Content content;

	@Data
	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class Content {
		private String Customer_Name;
		private String Customer_Address;
		private String Meter_Number;
		private String Customer_ID;
		private String message;
	}
}

