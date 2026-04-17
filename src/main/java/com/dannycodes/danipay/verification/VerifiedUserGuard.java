package com.dannycodes.danipay.verification;

import com.dannycodes.danipay.auth.service.ActorAccountService;
import com.dannycodes.danipay.common.web.ConflictException;
import com.dannycodes.danipay.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class VerifiedUserGuard {

	private final ActorAccountService actorAccountService;

	@Value("${danipay.verification.requiredForMoneyOps:true}")
	private boolean requiredForMoneyOps;

	public void requireVerifiedForMoneyOps() {
		if (!requiredForMoneyOps) {
			return;
		}
		Long userId = CurrentUser.id();
		ActorAccountService.ActorAccount actor = actorAccountService.get(userId);
		if (!actor.emailVerified() || !actor.phoneVerified()) {
			throw new ConflictException("Verify email and phone before performing this action");
		}
	}
}
