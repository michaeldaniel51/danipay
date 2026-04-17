package com.dannycodes.danipay.compliance.service;

import com.dannycodes.danipay.audit.service.AuditService;
import com.dannycodes.danipay.auth.service.ActorAccountService;
import com.dannycodes.danipay.common.web.NotFoundException;
import com.dannycodes.danipay.compliance.dto.ProfileResponse;
import com.dannycodes.danipay.compliance.dto.UpdateProfileRequest;
import com.dannycodes.danipay.compliance.entity.CustomerProfile;
import com.dannycodes.danipay.compliance.entity.KycTier;
import com.dannycodes.danipay.compliance.entity.SourceOfFunds;
import com.dannycodes.danipay.compliance.repository.CustomerProfileRepository;
import com.dannycodes.danipay.security.CurrentUser;
import java.time.Instant;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProfileAppService {

	private final CustomerProfileRepository customerProfileRepository;
	private final ActorAccountService actorAccountService;
	private final AuditService auditService;

	public ProfileResponse me(HttpServletRequest httpRequest) {
		Long userId = CurrentUser.id();
		CustomerProfile profile = customerProfileRepository.findBySubjectId(userId)
			.orElseThrow(() -> new NotFoundException("Profile not found"));
		auditService.log(userId, "PROFILE_VIEW", "CustomerProfile", String.valueOf(profile.getId()), httpRequest, Map.of());
		return toResponse(profile);
	}

	public ProfileResponse update(UpdateProfileRequest body, HttpServletRequest httpRequest) {
		Long userId = CurrentUser.id();
		CustomerProfile profile = customerProfileRepository.findBySubjectId(userId)
			.orElseGet(() -> CustomerProfile.builder()
				.subjectId(userId)
				.tier(KycTier.TIER_0)
				.pep(false)
				.termsAcceptedAt(Instant.now())
				.privacyAcceptedAt(Instant.now())
				.build());

		String updatedFirstName = null;
		String updatedLastName = null;
		String updatedMiddleName = null;
		boolean nameChanged = false;

		if (body.getFirstName() != null) {
			String firstName = body.getFirstName().trim();
			if (firstName.isBlank()) {
				throw new IllegalArgumentException("firstName cannot be blank");
			}
			profile.setFirstName(firstName);
			updatedFirstName = firstName;
			nameChanged = true;
		}
		if (body.getLastName() != null) {
			String lastName = body.getLastName().trim();
			if (lastName.isBlank()) {
				throw new IllegalArgumentException("lastName cannot be blank");
			}
			profile.setLastName(lastName);
			updatedLastName = lastName;
			nameChanged = true;
		}
		if (body.getMiddleName() != null) {
			String middleName = body.getMiddleName().trim();
			profile.setMiddleName(middleName.isBlank() ? null : middleName);
			updatedMiddleName = middleName.isBlank() ? null : middleName;
			nameChanged = true;
		}
		if (body.getDateOfBirth() != null) profile.setDateOfBirth(body.getDateOfBirth());
		if (body.getAddressLine1() != null) profile.setAddressLine1(body.getAddressLine1());
		if (body.getCity() != null) profile.setCity(body.getCity());
		if (body.getState() != null) profile.setState(body.getState());
		if (body.getCountry() != null) profile.setCountry(body.getCountry());
		if (body.getPostalCode() != null) profile.setPostalCode(body.getPostalCode());
		if (body.getPep() != null) profile.setPep(body.getPep());
		if (body.getSourceOfFunds() != null) {
			profile.setSourceOfFunds(SourceOfFunds.valueOf(body.getSourceOfFunds().trim().toUpperCase()));
		}

		if (nameChanged) {
			ActorAccountService.ActorAccount actor = actorAccountService.get(userId);
			actorAccountService.updateNames(
				userId,
				updatedFirstName == null ? actor.firstName() : updatedFirstName,
				updatedLastName == null ? actor.lastName() : updatedLastName,
				body.getMiddleName() == null ? actor.middleName() : updatedMiddleName
			);
		}
		CustomerProfile saved = customerProfileRepository.save(profile);
		auditService.log(userId, "PROFILE_UPDATE", "CustomerProfile", String.valueOf(saved.getId()), httpRequest, Map.of(
			"fields", "partial"
		));
		return toResponse(saved);
	}

	private ProfileResponse toResponse(CustomerProfile profile) {
		return ProfileResponse.builder()
			.userId(profile.getSubjectId())
			.tier(profile.getTier().name())
			.firstName(profile.getFirstName())
			.lastName(profile.getLastName())
			.middleName(profile.getMiddleName())
			.dateOfBirth(profile.getDateOfBirth())
			.addressLine1(profile.getAddressLine1())
			.city(profile.getCity())
			.state(profile.getState())
			.country(profile.getCountry())
			.postalCode(profile.getPostalCode())
			.sourceOfFunds(profile.getSourceOfFunds() == null ? null : profile.getSourceOfFunds().name())
			.pep(profile.isPep())
			.createdAt(profile.getCreatedAt())
			.updatedAt(profile.getUpdatedAt())
			.build();
	}
}
