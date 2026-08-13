package com.example.billdesk.utils;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AesGcmUtilTest {

    private static final String AES_KEY_B64 = "ABCDEFGHIJKLMNOPQRSTUVWXYZABCDEF";

    @Test
    void encrypt_matchesDocVector_paymentRequest() {
        String plaintext = "Action.ShoppingMall.Login.Init=Y&BankId=049&MD=P&PID=000001234&PRN=S8F645J4736274G"
                + "&ITC=TEST ITC&AMT=10.00&CRN=INR&USER_LANG_ID=001&STATFLG=H&UserType=1&AppType=corporate"
                + "&CG=Y&RU=https://merchantdomain/responseurl"
                + "&HASH=42becafb516ca0d9afd2243feb152555b388ef0a4bf4291d3de87cc03e3c3359";
        String iv = "J+ZuX4JQ7SWg41qb";
        String expected = "BNWjEj95gQLvqMAGRh8lCpSKotWN9NjrsQiKKMGuQUsNXNNAyLUvSCteI2bFXfKskLaKKjfzR5o1W5vR/DpioGsrJoA2p9jKi8B29pc8RWgGnN1KISkKJH0PjmHcaAcS8Y0aaz9HW6FaFaHSKbek1K0iYEjOCceP6p8pY1VrPvDaEZc3M4Vpcuydi82Ev0HPusW3JrHXITuvyAWvrSI8uKJXT7xBx80t/7TbIg6ZUF01ppLCe+oJHW8o2A2/iXcC2ieVXY/8JFHQbOgSW80CseSaafT7SMGiKTxx7Ur+J4O17lCK8JX2eSz3xgeEYzFzSITPu6+eS+FfB6oJH+DIw2nCPFL590KsegZo+hApYtJSSITvX2cKzFijeY3Y3iEE0NhWt1YyHhZX8g==";

        assertEquals(expected, AesGcmUtil.encrypt(plaintext, AES_KEY_B64, iv));
    }

    @Test
    void decrypt_matchesDocVector_paymentResponse() {
        String enc = "FVY5ks361JKAS/ZF5Hvuz5EDu7bz2CURTvYkQLaEt129mN13s8RLpuzCN0x2wzDPo6pBsuThzQcW4ablXm4apKPd+BzktIXNoyhkLGi/Q6QdM0/GR9WeepawsniW4n+AsdDMAy3NGqd9wcpLrIaJrZKL968/J8OB8jmZAZfvDyU6sxMuwmV5FSZ0TvcjK9Fw79sLQJBj2JhbaqWHIKuKzbW6UIjzAPT7TSTAZhGveaA=";
        String iv = "CVmWizAIxLgZTs1Y";
        String expected = "AMT=10.00&BID=987654&ITC=TEST ITC&PRN= S8F645J4736274G&STATFLG=H&PID=000001234&PAID=Y"
                + "&RESP_HASH=288fd7ae790dc8b1df30079c58a62eaad59de5102bdad9d43d71302edb822137";

        assertEquals(expected, AesGcmUtil.decrypt(enc, AES_KEY_B64, iv));
    }

    @Test
    void encryptThenDecrypt_roundTrip_recoversOriginalPlaintext() {
        String original = "PID=000999888&PRN=ROUNDTRIP-TEST-001&ITC=TESTORDER&AMT=42.50";
        String iv = AesGcmUtil.generateIv();

        String encrypted = AesGcmUtil.encrypt(original, AES_KEY_B64, iv);
        String decrypted = AesGcmUtil.decrypt(encrypted, AES_KEY_B64, iv);

        assertEquals(original, decrypted);
    }

    @Test
    void encrypt_withDifferentIv_producesDifferentCiphertext() {
        String plaintext = "same plaintext";
        String iv1 = AesGcmUtil.generateIv();
        String iv2 = AesGcmUtil.generateIv();

        String enc1 = AesGcmUtil.encrypt(plaintext, AES_KEY_B64, iv1);
        String enc2 = AesGcmUtil.encrypt(plaintext, AES_KEY_B64, iv2);

        assertNotEquals(enc1, enc2, "Same plaintext with different IVs must not produce identical ciphertext");
    }

    @Test
    void generateIv_producesUnique12ByteValuesEachCall() {
        String iv1 = AesGcmUtil.generateIv();
        String iv2 = AesGcmUtil.generateIv();

        assertNotEquals(iv1, iv2);
        assertEquals(12, java.util.Base64.getDecoder().decode(iv1).length);
        assertEquals(12, java.util.Base64.getDecoder().decode(iv2).length);
    }

    @Test
    void decrypt_withWrongKey_throwsException() {
        String iv = AesGcmUtil.generateIv();
        String encrypted = AesGcmUtil.encrypt("secret data", AES_KEY_B64, iv);

        String wrongKey = "ZZZZZZZZZZZZZZZZZZZZZZZZZZZZZZZZ"; // different 32-char key, base64-decodable

        assertThrows(RuntimeException.class,
                () -> AesGcmUtil.decrypt(encrypted, wrongKey, iv));
    }

    @Test
    void decrypt_withTamperedCiphertext_throwsException_provingAuthentication() {
        String iv = AesGcmUtil.generateIv();
        String encrypted = AesGcmUtil.encrypt("do not tamper with me", AES_KEY_B64, iv);

        // flip a character in the middle of the base64 ciphertext
        char[] chars = encrypted.toCharArray();
        chars[chars.length / 2] = chars[chars.length / 2] == 'A' ? 'B' : 'A';
        String tampered = new String(chars);

        assertThrows(RuntimeException.class,
                () -> AesGcmUtil.decrypt(tampered, AES_KEY_B64, iv),
                "GCM's authentication tag should reject tampered ciphertext");
    }
}