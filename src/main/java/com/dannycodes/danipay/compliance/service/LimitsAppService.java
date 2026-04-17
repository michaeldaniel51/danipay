package com.dannycodes.danipay.compliance.service;

import com.dannycodes.danipay.audit.service.AuditService;
import com.dannycodes.danipay.common.web.NotFoundException;
import com.dannycodes.danipay.compliance.dto.LimitsResponse;
import com.dannycodes.danipay.compliance.entity.CustomerProfile;
import com.dannycodes.danipay.compliance.limits.LimitsService;
import com.dannycodes.danipay.compliance.limits.TierLimits;
import com.dannycodes.danipay.compliance.repository.CustomerProfileRepository;
import com.dannycodes.danipay.security.CurrentUser;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LimitsAppService {

	private final CustomerProfileRepository customerProfileRepository;
	private final LimitsService limitsService;
	private final AuditService auditService;

	public LimitsResponse me(HttpServletRequest httpRequest) {
		Long userId = CurrentUser.id();
		CustomerProfile profile = customerProfileRepository.findBySubjectId(userId)
			.orElseThrow(() -> new NotFoundException("Profile not found"));

		TierLimits limits = limitsService.limitsFor(profile.getTier());
		auditService.log(userId, "LIMITS_VIEW", "CustomerProfile", String.valueOf(profile.getId()), httpRequest, Map.of(
			"tier", profile.getTier().name()
		));
		return LimitsResponse.builder()
			.tier(profile.getTier().name())
			.perTransactionLimit(limits.getPerTransactionLimit())
			.dailyInflowLimit(limits.getDailyInflowLimit())
			.dailyOutflowLimit(limits.getDailyOutflowLimit())
			.balanceLimit(limits.getBalanceLimit())
			.build();
	}
}
