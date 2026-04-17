package com.dannycodes.danipay.bills.provider.vtpass;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class VtpassRequeryResponse {
	private String code;

	@JsonProperty("response_description")
	private String responseDescription;

	private Content content;

	@Data
	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class Content {
		private Transactions transactions;
	}

	@Data
	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class Transactions {
		private String status;

		@JsonProperty("transactionId")
		private String transactionId;

		@JsonProperty("request_id")
		private String requestId;
	}
}

