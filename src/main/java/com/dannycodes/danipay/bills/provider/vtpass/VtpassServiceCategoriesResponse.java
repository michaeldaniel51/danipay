package com.dannycodes.danipay.bills.provider.vtpass;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class VtpassServiceCategoriesResponse {
	private String response_description;
	private Content content;

	@Data
	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class Content {
		private java.util.List<Category> categories;
	}

	@Data
	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class Category {
		private String identifier;
		private String name;
	}
}

