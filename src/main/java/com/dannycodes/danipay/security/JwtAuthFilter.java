package com.dannycodes.danipay.security;

import com.dannycodes.danipay.auth.entity.Client;
import com.dannycodes.danipay.auth.entity.ClientStatus;
import com.dannycodes.danipay.auth.entity.User;
import com.dannycodes.danipay.auth.repository.UserRepository;
import com.dannycodes.danipay.auth.repository.ClientRepository;
import com.dannycodes.danipay.auth.entity.UserStatus;
import com.dannycodes.danipay.common.web.UnauthorizedException;
import com.dannycodes.danipay.security.rbac.service.RbacService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

	private final JwtService jwtService;
	private final UserRepository userRepository;
	private final ClientRepository clientRepository;
	private final RbacService rbacService;

	public JwtAuthFilter(JwtService jwtService, UserRepository userRepository, ClientRepository clientRepository, RbacService rbacService) {
		this.jwtService = jwtService;
		this.userRepository = userRepository;
		this.clientRepository = clientRepository;
		this.rbacService = rbacService;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
		throws ServletException, IOException {

		String path = request.getRequestURI();
		if (path.startsWith("/h2-console")) {
			filterChain.doFilter(request, response);
			return;
		}

		String header = request.getHeader(HttpHeaders.AUTHORIZATION);
		if (header == null || header.isBlank()) {
			filterChain.doFilter(request, response);
			return;
		}
		if (!header.regionMatches(true, 0, "Bearer ", 0, "Bearer ".length())) {
			throw new UnauthorizedException("Authorization header must be Bearer token");
		}
		String token = header.substring("Bearer ".length()).trim();
		if (token.isBlank()) {
			throw new UnauthorizedException("Invalid token");
		}

		try {
			Claims claims = jwtService.parseAndValidate(token);
			Long subjectId = jwtService.getUserId(claims);
			List<GrantedAuthority> authorities;
			if (ActorIds.isClientSubjectId(subjectId)) {
				Long clientId = ActorIds.toClientId(subjectId);
				Client client = clientRepository.findById(clientId).orElseThrow(() -> new UnauthorizedException("Invalid token"));
				if (client.getStatus() != ClientStatus.ACTIVE) {
					if (client.getStatus() == ClientStatus.DISABLED) {
						throw new UnauthorizedException("User is disabled");
					}
					if (client.getStatus() == ClientStatus.FROZEN) {
						throw new UnauthorizedException("User is frozen");
					}
				}
				authorities = List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER"));
			} else {
				User user = userRepository.findById(subjectId).orElseThrow(() -> new UnauthorizedException("Invalid token"));
				if (user.getStatus() != UserStatus.ACTIVE) {
					if (user.getStatus() == UserStatus.DISABLED) {
						throw new UnauthorizedException("User is disabled");
					}
					if (user.getStatus() == UserStatus.FROZEN) {
						throw new UnauthorizedException("User is frozen");
					}
				}
				authorities = rbacService.authoritiesForUser(subjectId);
			}

			var auth = new UsernamePasswordAuthenticationToken(subjectId, null, authorities);
			SecurityContextHolder.getContext().setAuthentication(auth);
			filterChain.doFilter(request, response);
		} catch (UnauthorizedException e) {
			throw e;
		} catch (Exception e) {
			throw new UnauthorizedException("Invalid token");
		}
	}
}
