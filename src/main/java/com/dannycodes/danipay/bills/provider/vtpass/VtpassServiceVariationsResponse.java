package com.dannycodes.danipay.bills.provider.vtpass;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class VtpassServiceVariationsResponse {
	@JsonProperty("response_description")
	private String responseDescription;
	private Content content;

	@Data
	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class Content {
		@JsonProperty("ServiceName")
		private String serviceName;
		@JsonProperty("serviceID")
		private String serviceId;
		private java.util.List<Variation> variations;
	}

	@Data
	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class Variation {
		private String name;
		@JsonProperty("variation_code")
		private String variationCode;
		private String amount;
	}
}

