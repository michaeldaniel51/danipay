package com.dannycodes.danipay.kyc.dojah;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DojahLookupResponse<T> {
	private T entity;
}

