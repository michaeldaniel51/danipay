package com.dannycodes.danipay.common.web;

import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.dao.IncorrectResultSizeDataAccessException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import com.dannycodes.danipay.audit.service.AuditService;

@RestControllerAdvice
public class RestExceptionHandler {

	private final AuditService auditService;

	public RestExceptionHandler(AuditService auditService) {
		this.auditService = auditService;
	}

	@ExceptionHandler({BadRequestException.class, ConflictException.class, NotFoundException.class, UnauthorizedException.class})
	public ResponseEntity<ApiError> handleKnown(RuntimeException ex, HttpServletRequest request) {
		HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
		if (ex instanceof BadRequestException) {
			status = HttpStatus.BAD_REQUEST;
		} else if (ex instanceof ConflictException) {
			status = HttpStatus.CONFLICT;
		} else if (ex instanceof NotFoundException) {
			status = HttpStatus.NOT_FOUND;
		} else if (ex instanceof UnauthorizedException) {
			status = HttpStatus.UNAUTHORIZED;
		}

		logFailure(ex, status, request);

		return ResponseEntity.status(status).body(ApiError.builder()
			.timestamp(Instant.now())
			.status(status.value())
			.error(status.getReasonPhrase())
			.message(ex.getMessage())
			.path(request.getRequestURI())
			.build());
	}

	@ExceptionHandler({IllegalArgumentException.class, MethodArgumentNotValidException.class})
	public ResponseEntity<ApiError> handleBadRequest(Exception ex, HttpServletRequest request) {
		HttpStatus status = HttpStatus.BAD_REQUEST;
		logFailure(ex, status, request);
		return ResponseEntity.status(status).body(ApiError.builder()
			.timestamp(Instant.now())
			.status(status.value())
			.error(status.getReasonPhrase())
			.message(ex.getMessage())
			.path(request.getRequestURI())
			.build());
	}

	@ExceptionHandler(IncorrectResultSizeDataAccessException.class)
	public ResponseEntity<ApiError> handleIncorrectResultSize(IncorrectResultSizeDataAccessException ex,
		HttpServletRequest request) {
		HttpStatus status = HttpStatus.CONFLICT;
		logFailure(ex, status, request);
		return ResponseEntity.status(status).body(ApiError.builder()
			.timestamp(Instant.now())
			.status(status.value())
			.error(status.getReasonPhrase())
			.message("Multiple active OTP codes found. Please resend OTP and try again.")
			.path(request.getRequestURI())
			.build());
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiError> handleUnknown(Exception ex, HttpServletRequest request) {
		HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
		logFailure(ex, status, request);
		return ResponseEntity.status(status).body(ApiError.builder()
			.timestamp(Instant.now())
			.status(status.value())
			.error(status.getReasonPhrase())
			.message("Unexpected error")
			.path(request.getRequestURI())
			.build());
	}

	private void logFailure(Exception ex, HttpStatus status, HttpServletRequest request) {
		Long userId = safeUserId();
		Map<String, Object> meta = new LinkedHashMap<>();
		meta.put("method", request.getMethod());
		meta.put("path", request.getRequestURI());
		meta.put("status", status.value());
		meta.put("exception", ex.getClass().getSimpleName());
		meta.put("message", ex.getMessage());
		auditService.log(userId, "API_ERROR", "HttpRequest", null, request, meta);
	}

	private Long safeUserId() {
		try {
			Authentication auth = SecurityContextHolder.getContext().getAuthentication();
			if (auth == null || auth.getPrincipal() == null) {
				return null;
			}
			Object p = auth.getPrincipal();
			if (p instanceof Long l) {
				return l;
			}
			if (p instanceof String s) {
				return Long.valueOf(s);
			}
			return null;
		} catch (Exception ignored) {
			return null;
		}
	}
}
