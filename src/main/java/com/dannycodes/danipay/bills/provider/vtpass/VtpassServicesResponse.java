package com.dannycodes.danipay.bills.provider.vtpass;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class VtpassServicesResponse {
	@JsonProperty("response_description")
	private String responseDescription;
	private Content content;

	@Data
	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class Content {
		private java.util.List<Service> services;
	}

	@Data
	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class Service {
		@JsonProperty("serviceID")
		private String serviceId;
		private String name;
		private String identifier;
	}
}

