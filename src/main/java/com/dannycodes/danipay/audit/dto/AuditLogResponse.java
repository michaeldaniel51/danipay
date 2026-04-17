package com.dannycodes.danipay.audit.dto;

import java.time.Instant;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class AuditLogResponse {
	Long id;
	Long userId;
	String action;
	String entityType;
	String entityId;
	String ipAddress;
	String userAgent;
	String metadataJson;
	Instant createdAt;
}

