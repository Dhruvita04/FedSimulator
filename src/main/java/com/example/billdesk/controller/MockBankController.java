package com.example.billdesk.controller;

import com.example.billdesk.config.FedNetProperties;
import com.example.billdesk.dto.SimulatorScenarioDto;
import com.example.billdesk.service.SimulatorScenarioService;
import com.example.billdesk.utils.AesGcmUtil;
import com.example.billdesk.utils.HmacUtil;
import com.example.billdesk.utils.QueryStringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Local mock bank used for development/testing.
 * NOT part of the real production integration.
 */
@RestController
@RequestMapping("/api/mock-bank")
public class MockBankController {

    @Autowired
    private FedNetProperties fedNet;

    @Autowired
    private SimulatorScenarioService scenarioService;

    /** Request body for /pay — enc/iv arrive as JSON, not query params. */
    public static class PayRequest {
        public String enc;
        public String iv;
    }

    /** Request body for /verify — same fix. */
    public static class VerifyRequest {
        public String enc;
        public String iv;
    }

    @PostMapping("/pay")
    public ResponseEntity<Map<String, Object>> pay(@RequestBody PayRequest req) {

        SimulatorScenarioDto scenario = scenarioService.getScenario();

        if (scenario.getDelayMs() != null && scenario.getDelayMs() > 0) {
            try {
                Thread.sleep(scenario.getDelayMs());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        String plain = AesGcmUtil.decrypt(req.enc, fedNet.getAesKey(), req.iv);
        Map<String, String> params = QueryStringUtil.parse(plain);

        String pid = params.get("PID");
        String prn = params.get("PRN");
        String itc = params.get("ITC");
        String amt = params.get("AMT");

        String outcome = scenario.getOutcome();

        // PENDING = doc's "no response from bank" — return early, no encrypted payload at all
        if ("PENDING".equals(outcome)) {
            Map<String, Object> response = new LinkedHashMap<>();
            response.put("status", "PENDING");
            response.put("message", "No response received from bank — use the Status Check flow.");
            response.put("pendingReason",
                    scenario.getPendingReason() == null || scenario.getPendingReason().isBlank()
                            ? "Payment is pending" : scenario.getPendingReason());
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
        }

        String bid = String.valueOf(ThreadLocalRandom.current().nextInt(100000, 999999));
        String paid = "FAILURE".equals(outcome) ? "N" : "Y";

        String hmacInput = String.join("|", pid, prn, itc, amt, bid, paid);
        String respHash = HmacUtil.calculateHmac(hmacInput, fedNet.getHmacRespKey());

        StringBuilder respPlain = new StringBuilder();
        respPlain.append("AMT=").append(amt)
                .append("&BID=").append(bid)
                .append("&ITC=").append(itc)
                .append("&PRN=").append(prn)
                .append("&STATFLG=H")
                .append("&PID=").append(pid)
                .append("&PAID=").append(paid)
                .append("&RESP_HASH=").append(respHash);

        String failureCode = null;
        String failureReason = null;
        if ("FAILURE".equals(outcome)) {
            failureCode = scenario.getFailureCode();
            failureReason = scenario.getFailureReason();
            if (failureCode == null || failureCode.isBlank()) failureCode = "SIM_FAILURE";
            if (failureReason == null || failureReason.isBlank()) failureReason = "Simulated payment failure";

            respPlain.append("&RESP_CODE=").append(failureCode);
            respPlain.append("&RESP_MSG=").append(failureReason);
        }

        String responseIv = AesGcmUtil.generateIv();
        String encresp = AesGcmUtil.encrypt(respPlain.toString(), fedNet.getAesKey(), responseIv);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", "RESPONDED");
        response.put("encresp", encresp);
        response.put("iv", responseIv);
        response.put("bid", bid);
        response.put("simulatedOutcome", outcome);
        response.put("paid", paid);
        response.put("failureCode", failureCode);
        response.put("failureReason", failureReason);
        response.put("hmacInput", hmacInput);
        response.put("responseHash", respHash);

        return ResponseEntity.ok(response);
    }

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

        String respPlain = "PID=" + pid
                + "&BID=" + bid
                + "&PRN=" + prn
                + "&ITC=" + itc
                + "&AMT=" + amt
                + "&VER_STATUS=" + verStatus
                + "&RESP_HASH=" + respHash;

        String responseIv = AesGcmUtil.generateIv();
        String encResponse = AesGcmUtil.encrypt(respPlain, fedNet.getAesKey(), responseIv);

        Map<String, String> response = new LinkedHashMap<>();
        response.put("enc", encResponse);
        response.put("iv", responseIv);
        return response;
    }
}