package com.dannycodes.danipay.common.crypto;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class CryptoService {

	private static final SecureRandom RANDOM = new SecureRandom();

	private final SecretKeySpec key;

	public CryptoService(@Value("${danipay.crypto.keyBase64:}") String keyBase64) {
		if (keyBase64 == null || keyBase64.isBlank()) {
			this.key = null;
			return;
		}
		byte[] bytes = Base64.getDecoder().decode(keyBase64);
		if (bytes.length != 32) {
			throw new IllegalArgumentException("danipay.crypto.keyBase64 must be 32 bytes (base64-encoded)");
		}
		this.key = new SecretKeySpec(bytes, "AES");
	}

	public String encrypt(String plaintext) {
		if (plaintext == null) {
			return null;
		}
		if (key == null) {
			throw new IllegalStateException("Encryption key not configured (danipay.crypto.keyBase64)");
		}

		try {
			byte[] iv = new byte[12];
			RANDOM.nextBytes(iv);
			Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
			cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(128, iv));
			byte[] ciphertext = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));

			ByteBuffer out = ByteBuffer.allocate(1 + iv.length + ciphertext.length);
			out.put((byte) 1); // version
			out.put(iv);
			out.put(ciphertext);
			return Base64.getEncoder().encodeToString(out.array());
		} catch (Exception e) {
			throw new IllegalStateException("Encryption failed", e);
		}
	}

	public String decrypt(String encoded) {
		if (encoded == null) {
			return null;
		}
		if (key == null) {
			throw new IllegalStateException("Encryption key not configured (danipay.crypto.keyBase64)");
		}

		try {
			byte[] all = Base64.getDecoder().decode(encoded);
			ByteBuffer buf = ByteBuffer.wrap(all);
			byte version = buf.get();
			if (version != 1) {
				throw new IllegalArgumentException("Unsupported ciphertext version: " + version);
			}
			byte[] iv = new byte[12];
			buf.get(iv);
			byte[] ciphertext = new byte[buf.remaining()];
			buf.get(ciphertext);

			Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
			cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(128, iv));
			byte[] plaintext = cipher.doFinal(ciphertext);
			return new String(plaintext, StandardCharsets.UTF_8);
		} catch (Exception e) {
			throw new IllegalStateException("Decryption failed", e);
		}
	}
}
