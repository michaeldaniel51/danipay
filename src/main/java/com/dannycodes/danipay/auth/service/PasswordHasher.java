package com.dannycodes.danipay.auth.service;

import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import lombok.Value;
import org.springframework.stereotype.Component;

@Component
public class PasswordHasher {

	private static final SecureRandom RANDOM = new SecureRandom();
	private static final int ITERATIONS = 120_000;
	private static final int KEY_LENGTH_BITS = 256;

	public SaltAndHash hash(char[] password) {
		byte[] salt = new byte[16];
		RANDOM.nextBytes(salt);
		byte[] derived = derive(password, salt);
		return new SaltAndHash(
			Base64.getEncoder().encodeToString(salt),
			Base64.getEncoder().encodeToString(derived)
		);
	}

	public boolean verify(char[] password, String saltBase64, String hashBase64) {
		byte[] salt = Base64.getDecoder().decode(saltBase64);
		byte[] expected = Base64.getDecoder().decode(hashBase64);
		byte[] actual = derive(password, salt);
		return java.security.MessageDigest.isEqual(expected, actual);
	}

	private byte[] derive(char[] password, byte[] salt) {
		try {
			PBEKeySpec spec = new PBEKeySpec(password, salt, ITERATIONS, KEY_LENGTH_BITS);
			SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
			return skf.generateSecret(spec).getEncoded();
		} catch (Exception e) {
			throw new IllegalStateException("Password hashing failed", e);
		}
	}

	@Value
	public static class SaltAndHash {
		String saltBase64;
		String hashBase64;
	}
}

