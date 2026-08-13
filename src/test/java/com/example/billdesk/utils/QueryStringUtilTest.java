package com.example.billdesk.utils;

import org.junit.jupiter.api.Test;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class QueryStringUtilTest {

    @Test
    void parse_simpleQueryString_returnsAllPairs() {
        Map<String, String> result = QueryStringUtil.parse("A=1&B=2&C=3");

        assertEquals("1", result.get("A"));
        assertEquals("2", result.get("B"));
        assertEquals("3", result.get("C"));
        assertEquals(3, result.size());
    }

    @Test
    void parse_docPaymentResponseVector_extractsAllFieldsCorrectly() {
        // exact string this app decrypts from the doc's own payment-response example
        String decrypted = "AMT=10.00&BID=987654&ITC=TEST ITC&PRN= S8F645J4736274G&STATFLG=H"
                + "&PID=000001234&PAID=Y&RESP_HASH=288fd7ae790dc8b1df30079c58a62eaad59de5102bdad9d43d71302edb822137";

        Map<String, String> params = QueryStringUtil.parse(decrypted);

        assertEquals("10.00", params.get("AMT"));
        assertEquals("987654", params.get("BID"));
        assertEquals("TEST ITC", params.get("ITC"));
        assertEquals(" S8F645J4736274G", params.get("PRN")); // leading space preserved deliberately — must not be trimmed here
        assertEquals("Y", params.get("PAID"));
        assertEquals("000001234", params.get("PID"));
    }

    @Test
    void parse_preservesLeadingSpaceInValue_doesNotAutoTrim() {
        Map<String, String> params = QueryStringUtil.parse("PRN= S8F645J4736274G");
        assertEquals(" S8F645J4736274G", params.get("PRN"),
                "QueryStringUtil must not trim values — HMAC validation depends on exact bank-supplied string");
    }

    @Test
    void parse_ignoresPairWithNoEquals() {
        Map<String, String> params = QueryStringUtil.parse("A=1&malformed&B=2");
        assertEquals("1", params.get("A"));
        assertEquals("2", params.get("B"));
        assertFalse(params.containsKey("malformed"));
    }

    @Test
    void parse_emptyString_returnsEmptyMap() {
        Map<String, String> params = QueryStringUtil.parse("");
        assertTrue(params.isEmpty());
    }

    @Test
    void parse_valueWithEqualsSign_keepsFullValueAfterFirstEquals() {
        Map<String, String> params = QueryStringUtil.parse("RU=https://example.com/cb?x=1");
        assertEquals("https://example.com/cb?x=1", params.get("RU"));
    }
}