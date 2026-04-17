package com.dannycodes.danipay.common.web;

import java.nio.charset.StandardCharsets;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

public final class CsvResponse {
	private CsvResponse() {
	}

	public static ResponseEntity<byte[]> download(String filename, String csv) {
		byte[] bytes = (csv == null ? "" : csv).getBytes(StandardCharsets.UTF_8);
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(new MediaType("text", "csv", StandardCharsets.UTF_8));
		headers.setContentDisposition(ContentDisposition.attachment().filename(filename).build());
		return ResponseEntity.ok().headers(headers).body(bytes);
	}
}

