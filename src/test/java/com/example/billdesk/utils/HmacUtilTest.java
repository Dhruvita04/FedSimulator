package com.example.billdesk.utils;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HmacUtilTest {

    // Vectors below were independently verified against the integration doc's own worked examples.

    @Test
    void paymentRequestHmac_matchesDocVector() {
        String input = "000001234|S8F645J4736274G|TEST ITC|10.00";
        String key = "38A827FB1C35DF1E4DFBCF9753510B2447C1E30CACB70CBDB05E48DD95C29F8";
        String expected = "42becafb516ca0d9afd2243feb152555b388ef0a4bf4291d3de87cc03e3c3359";

        assertEquals(expected, HmacUtil.calculateHmac(input, key));
    }

    @Test
    void paymentRequestHmac_withAccNo_producesDifferentHash() {
        String withoutAcc = HmacUtil.calculateHmac(
                "000001234|S8F645J4736274G|TEST ITC|10.00",
                "38A827FB1C35DF1E4DFBCF9753510B2447C1E30CACB70CBDB05E48DD95C29F8");
        String withAcc = HmacUtil.calculateHmac(
                "000001234|S8F645J4736274G|TEST ITC|12345678912345|10.00",
                "38A827FB1C35DF1E4DFBCF9753510B2447C1E30CACB70CBDB05E48DD95C29F8");

        assertNotEquals(withoutAcc, withAcc);
    }

    @Test
    void paymentResponseHmac_matchesDocVector() {
        String input = "000001234|S8F645J4736274G|TEST ITC|10.00|987654|Y";
        String key = "40CB713F63EFDFEC2639DDF86D9473D64B12D741B50BCE6FDEFB780805D3228A";
        String expected = "288fd7ae790dc8b1df30079c58a62eaad59de5102bdad9d43d71302edb822137";

        assertEquals(expected, HmacUtil.calculateHmac(input, key));
    }

    @Test
    void verificationRequestHmac_matchesDocVector() {
        String input = "000001234|4567890|S8F645J4736274G|TEST ITC|10.00";
        String key = "0CB713F63EFDFEC2639DDF86D9473D64B12D741B50BCE6FDEFB780805D3228A";
        String expected = "a7a5d74982cf54a9a4311c3e067c5d3738c39e9a39bd4acd3f4345d8bc5b87aa";

        assertEquals(expected, HmacUtil.calculateHmac(input, key));
    }

    @Test
    void verificationResponseHmac_matchesDocVector() {
        String input = "000001234|S8F645J4736274G|TEST ITC|10.00|4567890|S";
        String key = "40CB713F63EFDFEC2639DDF86D9473D64B12D741B50BCE6FDEFB780805D3228A";
        String expected = "3b7252e34cdc890dc40fc9f7f7c01aa99dc3e1c5e002dddfe4dd283528e4a47d";

        assertEquals(expected, HmacUtil.calculateHmac(input, key));
    }

    @Test
    void hmac_isDeterministic_sameInputSameKeyProducesSameHash() {
        String h1 = HmacUtil.calculateHmac("A|B|C", "somekey");
        String h2 = HmacUtil.calculateHmac("A|B|C", "somekey");
        assertEquals(h1, h2);
    }

    @Test
    void hmac_differentKeys_produceDifferentHashes() {
        String h1 = HmacUtil.calculateHmac("A|B|C", "key1");
        String h2 = HmacUtil.calculateHmac("A|B|C", "key2");
        assertNotEquals(h1, h2);
    }

    @Test
    void hmac_outputIsLowercaseHex() {
        String h = HmacUtil.calculateHmac("test", "key");
        assertTrue(h.matches("^[0-9a-f]+$"), "HMAC output should be lowercase hex, was: " + h);
    }

    @Test
    void hmac_throwsOnNullKey() {
        assertThrows(RuntimeException.class,
                () -> HmacUtil.calculateHmac("data", null));
    }
}