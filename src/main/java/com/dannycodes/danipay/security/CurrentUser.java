package com.dannycodes.danipay.security;

import com.dannycodes.danipay.common.web.UnauthorizedException;
import java.util.Collection;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

public final class CurrentUser {
	private CurrentUser() {
	}

	public static Long id() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth == null || auth.getPrincipal() == null) {
			throw new UnauthorizedException("Unauthenticated");
		}
		if (auth.getPrincipal() instanceof Long id) {
			return id;
		}
		if (auth.getPrincipal() instanceof String s) {
			return Long.valueOf(s);
		}
		throw new UnauthorizedException("Unauthenticated");
	}

	public static String role() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth == null) {
			throw new UnauthorizedException("Unauthenticated");
		}
		Collection<? extends GrantedAuthority> authorities = auth.getAuthorities();
		if (authorities == null) {
			return null;
		}
		return authorities.stream()
			.map(GrantedAuthority::getAuthority)
			.filter(a -> a != null && a.startsWith("ROLE_"))
			.map(a -> a.substring("ROLE_".length()))
			.findFirst()
			.orElse(null);
	}
}
