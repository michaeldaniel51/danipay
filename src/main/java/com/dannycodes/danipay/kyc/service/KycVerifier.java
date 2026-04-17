package com.dannycodes.danipay.kyc.service;

import com.dannycodes.danipay.kyc.dojah.DojahBvnEntity;
import com.dannycodes.danipay.kyc.dojah.DojahClient;
import com.dannycodes.danipay.kyc.dojah.DojahLookupResponse;
import com.dannycodes.danipay.kyc.dojah.DojahNinEntity;
import com.dannycodes.danipay.kyc.dojah.DojahPassportEntity;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class KycVerifier {

	private final DojahClient dojahClient;

	public boolean verifyWithBvnAndNin(String fullName, LocalDate dob, String bvn, String nin) {
		DojahLookupResponse<DojahBvnEntity> bvnRes = dojahClient.lookupBvn(bvn);
		DojahLookupResponse<DojahNinEntity> ninRes = dojahClient.lookupNin(nin);
		if (bvnRes == null || bvnRes.getEntity() == null || ninRes == null || ninRes.getEntity() == null) {
			return false;
		}

		boolean nameOk = nameMatches(fullName, bvnRes.getEntity().getFirstName(), bvnRes.getEntity().getLastName())
			&& nameMatches(fullName, ninRes.getEntity().getFirstName(), ninRes.getEntity().getLastName());

		boolean dobOk = dob == null
			|| dobMatches(dob, bvnRes.getEntity().getDateOfBirth())
			|| dobMatches(dob, ninRes.getEntity().getDateOfBirth());

		return nameOk && dobOk;
	}

	public boolean verifyWithPassport(String fullName, LocalDate dob, String passportNumber) {
		String surname = extractSurname(fullName);
		if (surname == null) {
			return false;
		}
		DojahLookupResponse<DojahPassportEntity> passRes = dojahClient.lookupPassport(passportNumber, surname);
		if (passRes == null || passRes.getEntity() == null) {
			return false;
		}

		boolean nameOk = nameMatches(fullName, passRes.getEntity().getFirstName(), passRes.getEntity().getLastName());
		boolean dobOk = dob == null || dobMatches(dob, passRes.getEntity().getDateOfBirth());
		return nameOk && dobOk;
	}

	private boolean nameMatches(String fullName, String firstName, String lastName) {
		if (fullName == null || fullName.isBlank()) {
			return false;
		}
		String norm = normalize(fullName);
		return (firstName == null || firstName.isBlank() || norm.contains(normalize(firstName)))
			&& (lastName == null || lastName.isBlank() || norm.contains(normalize(lastName)));
	}

	private String normalize(String s) {
		return s.toLowerCase(Locale.ROOT).replaceAll("\\s+", " ").trim();
	}

	private boolean dobMatches(LocalDate expected, String remoteDob) {
		LocalDate parsed = parseDob(remoteDob);
		return parsed != null && parsed.equals(expected);
	}

	private LocalDate parseDob(String raw) {
		if (raw == null || raw.isBlank()) {
			return null;
		}
		String v = raw.trim();
		for (DateTimeFormatter fmt : new DateTimeFormatter[]{
			DateTimeFormatter.ISO_LOCAL_DATE,
			DateTimeFormatter.ofPattern("dd-MMM-yyyy", Locale.ENGLISH),
			DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.ENGLISH),
			DateTimeFormatter.ofPattern("dd-MM-yyyy", Locale.ENGLISH)
		}) {
			try {
				return LocalDate.parse(v, fmt);
			} catch (DateTimeParseException ignored) {
			}
		}
		return null;
	}

	private String extractSurname(String fullName) {
		if (fullName == null || fullName.isBlank()) {
			return null;
		}
		String[] parts = fullName.trim().split("\\s+");
		if (parts.length == 0) {
			return null;
		}
		return parts[parts.length - 1];
	}
}

