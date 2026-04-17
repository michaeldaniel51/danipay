package com.dannycodes.danipay.security;

import com.dannycodes.danipay.audit.service.AuditService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class JsonAuthenticationEntryPoint implements AuthenticationEntryPoint {

	private final ObjectMapper objectMapper;
	private final AuditService auditService;

	@Override
	public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) {
		try {
			Map<String, Object> meta = new LinkedHashMap<>();
			meta.put("method", request.getMethod());
			meta.put("path", request.getRequestURI());
			meta.put("status", 401);
			meta.put("message", authException == null ? "Unauthorized" : authException.getMessage());
			auditService.log(null, "AUTH_UNAUTHORIZED", "HttpRequest", null, request, meta);

			response.setStatus(401);
			response.setContentType(MediaType.APPLICATION_JSON_VALUE);
			objectMapper.writeValue(response.getOutputStream(), Map.of(
				"timestamp", Instant.now().toString(),
				"status", 401,
				"error", "Unauthorized",
				"message", "Unauthorized",
				"path", request.getRequestURI()
			));
		} catch (Exception ignored) {
		}
	}
}

