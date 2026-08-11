package com.example.billdesk.controller;

import com.example.billdesk.config.FedNetProperties;
import com.example.billdesk.utils.AesGcmUtil;
import com.example.billdesk.utils.HmacUtil;
import com.example.billdesk.utils.QueryStringUtil;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Stands in for FedNet during local development/testing so the full
 * checkout flow can be exercised without live bank connectivity.
 * NOT part of the real integration — remove before going live.
 */
@RestController
@RequestMapping("/api/mock-bank")
public class MockBankController {

    @Autowired private FedNetProperties fedNet;

    public static class PayRequest {
        @NotBlank public String enc;
        @NotBlank public String iv;
    }

    public static class VerifyRequest {
        @NotBlank public String enc;
        @NotBlank public String iv;
    }

    /** Simulates the customer completing login + debit account selection, and the bank's payment response. */
    @PostMapping("/pay")
    public Map<String, String> pay(@RequestBody PayRequest req) {
        String plain = AesGcmUtil.decrypt(req.enc, fedNet.getAesKey(), req.iv);
        Map<String, String> params = QueryStringUtil.parse(plain);

        String pid = params.get("PID");
        String prn = params.get("PRN");
        String itc = params.get("ITC");
        String amt = params.get("AMT");
        String bid = String.valueOf(ThreadLocalRandom.current().nextInt(100000, 999999));
        String paid = "Y";

        String hmacInput = String.join("|", pid, prn, itc, amt, bid, paid);
        String respHash = HmacUtil.calculateHmac(hmacInput, fedNet.getHmacRespKey());

        String respPlain = "AMT=" + amt + "&BID=" + bid + "&ITC=" + itc + "&PRN=" + prn
                + "&STATFLG=H&PID=" + pid + "&PAID=" + paid + "&RESP_HASH=" + respHash;

        String iv = AesGcmUtil.generateIv();
        String encresp = AesGcmUtil.encrypt(respPlain, fedNet.getAesKey(), iv);

        Map<String, String> response = new LinkedHashMap<>();
        response.put("encresp", encresp);
        response.put("iv", iv);
        response.put("bid", bid); // handy for the UI to display without decrypting client-side
        return response;
    }

    /** Simulates the bank's verification service response. */
    @PostMapping("/verify")
    public Map<String, String> verify(@RequestBody VerifyRequest req) {
        String plain = AesGcmUtil.decrypt(req.enc, fedNet.getAesKey(), req.iv);
        Map<String, String> params = QueryStringUtil.parse(plain);

        String pid = params.get("PID");
        String bid = params.get("BID");
        String prn = params.get("PRN");
        String itc = params.get("ITC");
        String amt = params.get("AMT");
        String verStatus = "S";

        String hmacInput = String.join("|", pid, prn, itc, amt, bid, verStatus);
        String respHash = HmacUtil.calculateHmac(hmacInput, fedNet.getHmacRespKey());

        String respPlain = "PID=" + pid + "&BID=" + bid + "&PRN=" + prn + "&ITC=" + itc
                + "&AMT=" + amt + "&VER_STATUS=" + verStatus + "&RESP_HASH=" + respHash;

        String iv = AesGcmUtil.generateIv();
        String enc = AesGcmUtil.encrypt(respPlain, fedNet.getAesKey(), iv);

        Map<String, String> response = new LinkedHashMap<>();
        response.put("enc", enc);
        response.put("iv", iv);
        return response;
    }
}