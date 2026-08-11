package com.example.billdesk.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class FedNetProperties {

    @Value("${fednet.hmac-key}")
    private String hmacKey; // for payment REQUEST hmac

    @Value("${fednet.hmac-resp-key}")
    private String hmacRespKey; // for payment RESPONSE + verification RESPONSE hmac

    @Value("${fednet.verify-hmac-key}")
    private String verifyHmacKey; // for verification REQUEST hmac

    @Value("${fednet.aes-key}")
    private String aesKey;

    @Value("${fednet.bank-id}")
    private String bankId;

    @Value("${fednet.base-url}")
    private String baseUrl;

    public String getHmacKey() { return hmacKey; }
    public String getHmacRespKey() { return hmacRespKey; }
    public String getVerifyHmacKey() { return verifyHmacKey; }
    public String getAesKey() { return aesKey; }
    public String getBankId() { return bankId; }
    public String getBaseUrl() { return baseUrl; }
}