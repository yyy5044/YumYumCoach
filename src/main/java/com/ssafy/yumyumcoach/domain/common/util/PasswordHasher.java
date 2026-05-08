package com.ssafy.yumyumcoach.domain.common.util;

import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * 비밀번호 해싱 유틸 (PBKDF2WithHmacSHA256)
 * - 가입 시: createSalt() → hash(rawPw, salt) 결과를 DB에 저장
 * - 로그인 시: verify(rawPw, savedSalt, savedHash)로 검증
 */
public final class PasswordHasher {
    private static final int ITERATIONS = 65_536;
    private static final int KEY_LENGTH = 256;

    private PasswordHasher() {}

    public static String createSalt() {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    public static String hash(String rawPassword, String base64Salt) {
        byte[] salt = Base64.getDecoder().decode(base64Salt);
        PBEKeySpec spec = new PBEKeySpec(rawPassword.toCharArray(), salt, ITERATIONS, KEY_LENGTH);
        try {
            SecretKeyFactory skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] hash = skf.generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("비밀번호 해싱 실패", e);
        } finally {
            spec.clearPassword();
        }
    }

    public static boolean verify(String rawPassword, String base64Salt, String encodedHash) {
        return hash(rawPassword, base64Salt).equals(encodedHash);
    }
}
