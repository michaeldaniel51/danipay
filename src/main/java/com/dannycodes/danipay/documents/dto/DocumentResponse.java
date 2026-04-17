package com.dannycodes.danipay.documents.dto;

import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class DocumentResponse {
	Long id;
	Long userId;
	String category;
	String documentType;
	String fileName;
	String contentType;
	long sizeBytes;
	String downloadUrl;
	Instant createdAt;
}
