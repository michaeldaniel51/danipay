package com.dannycodes.danipay.verification.service;

import com.dannycodes.danipay.audit.service.AuditService;
import com.dannycodes.danipay.security.CurrentUser;
import com.dannycodes.danipay.verification.entity.OtpChannel;
import com.dannycodes.danipay.verification.dto.ResendOtpRequest;
import com.dannycodes.danipay.verification.dto.VerifyOtpRequest;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class VerificationAppService {

	private final OtpService otpService;
	private final AuditService auditService;

	public Map<String, Object> verify(VerifyOtpRequest body, HttpServletRequest httpRequest) {
		Long userId = CurrentUser.id();
		OtpChannel channel = OtpService.parseChannel(body.getChannel());
		otpService.verify(userId, channel, body.getCode());
		auditService.log(userId, "OTP_VERIFY", "User", String.valueOf(userId), httpRequest, Map.of(
			"channel", body.getChannel()
		));
		return Map.of(
			"success", true,
			"message", channel == OtpChannel.SMS ? "OTP verified for your phone number" : "OTP verified for your email"
		);
	}

	public Map<String, Object> resend(ResendOtpRequest body, HttpServletRequest httpRequest) {
		Long userId = CurrentUser.id();
		OtpChannel channel = OtpService.parseChannel(body.getChannel());
		otpService.resend(userId, channel);
		auditService.log(userId, "OTP_RESEND", "User", String.valueOf(userId), httpRequest, Map.of(
			"channel", body.getChannel()
		));
		return Map.of(
			"success", true,
			"message", channel == OtpChannel.SMS ? "OTP has been sent to your phone number" : "OTP has been sent to your email"
		);
	}
}
