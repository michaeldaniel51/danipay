package com.dannycodes.danipay.audit.service;

import com.dannycodes.danipay.audit.entity.AuditLog;
import com.dannycodes.danipay.audit.repository.AuditLogRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuditService {

	private final AuditLogRepository auditLogRepository;
	private final ObjectMapper objectMapper;

	public void log(Long userId, String action, String entityType, String entityId, HttpServletRequest request, Map<String, Object> metadata) {
		String ip = request == null ? null : request.getRemoteAddr();
		String ua = request == null ? null : request.getHeader("User-Agent");

		String metadataJson = null;
		try {
			if (metadata != null && !metadata.isEmpty()) {
				metadataJson = objectMapper.writeValueAsString(metadata);
			}
		} catch (Exception ignored) {
		}

		auditLogRepository.save(AuditLog.builder()
			.userId(userId)
			.action(action)
			.entityType(entityType)
			.entityId(entityId)
			.ipAddress(ip)
			.userAgent(ua)
			.metadataJson(metadataJson)
			.build());
	}
}

