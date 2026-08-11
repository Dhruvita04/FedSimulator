package com.example.billdesk.utils;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;

public class AesGcmUtil {

    private static final String ALGO = "AES/GCM/NoPadding";
    private static final int GCM_TAG_LENGTH_BITS = 128; // 16-byte tag, appended to ciphertext by JCE

    /**
     * Encrypts plaintext using AES-GCM.
     * IMPORTANT: keyB64 and ivB64 as supplied by the bank are Base64 strings —
     * they must be Base64-decoded first to get the raw key/IV bytes (NOT used as raw ASCII).
     *
     * @param plaintext the query string to encrypt
     * @param keyB64    Base64-encoded key as shared by bank
     * @param ivB64     Base64-encoded IV as shared by bank (or generated fresh per request)
     * @return Base64-encoded ciphertext (tag appended at the end, JCE default behavior)
     */
    public static String encrypt(String plaintext, String keyB64, String ivB64) {
        try {
            byte[] keyBytes = Base64.getDecoder().decode(keyB64);
            byte[] ivBytes = Base64.getDecoder().decode(ivB64);

            SecretKeySpec keySpec = new SecretKeySpec(keyBytes, "AES");
            GCMParameterSpec gcmSpec = new GCMParameterSpec(GCM_TAG_LENGTH_BITS, ivBytes);

            Cipher cipher = Cipher.getInstance(ALGO);
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, gcmSpec);

            byte[] cipherBytes = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(cipherBytes);
        } catch (Exception e) {
            throw new RuntimeException("AES-GCM encryption failed", e);
        }
    }

    /**
     * Decrypts Base64 ciphertext (as received from bank) back to plaintext query string.
     */
    public static String decrypt(String cipherTextB64, String keyB64, String ivB64) {
        try {
            byte[] keyBytes = Base64.getDecoder().decode(keyB64);
            byte[] ivBytes = Base64.getDecoder().decode(ivB64);
            byte[] cipherBytes = Base64.getDecoder().decode(cipherTextB64);

            SecretKeySpec keySpec = new SecretKeySpec(keyBytes, "AES");
            GCMParameterSpec gcmSpec = new GCMParameterSpec(GCM_TAG_LENGTH_BITS, ivBytes);

            Cipher cipher = Cipher.getInstance(ALGO);
            cipher.init(Cipher.DECRYPT_MODE, keySpec, gcmSpec);

            byte[] plainBytes = cipher.doFinal(cipherBytes);
            return new String(plainBytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new RuntimeException("AES-GCM decryption failed", e);
        }
    }

    /** Generates a fresh random 12-byte IV, Base64-encoded — use this when building a new request. */
    public static String generateIv() {
        byte[] iv = new byte[12];
        new SecureRandom().nextBytes(iv);
        return Base64.getEncoder().encodeToString(iv);
    }
}