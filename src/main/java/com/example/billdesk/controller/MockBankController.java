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
import org.springframework.web.server.ResponseStatusException;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@RestController
@RequestMapping("/api/mock-bank")
public class MockBankController {

    @Autowired
    private FedNetProperties fedNet;

    @Autowired
    private SimulatorScenarioService scenarioService;

    public static class PayRequest {
        public String enc;
        public String iv;
    }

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

        if (scenario.isDropResponse()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Simulated network drop — bank connection reset");
        }

        String plain = AesGcmUtil.decrypt(req.enc, fedNet.getAesKey(), req.iv);
        Map<String, String> params = QueryStringUtil.parse(plain);

        String pid = params.get("PID");
        String prn = params.get("PRN");
        String itc = params.get("ITC");
        String amt = params.get("AMT");

        String outcome = scenario.getOutcome();

        if ("PENDING".equals(outcome)) {
            Map<String, Object> response = new LinkedHashMap<>();
            response.put("status", "PENDING");
            response.put("message", "No response received from bank — use the Status Check flow.");
            response.put("pendingReason",
                    scenario.getPendingReason() == null || scenario.getPendingReason().isBlank()
                            ? "Payment is pending" : scenario.getPendingReason());
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
        }

        String bid = scenario.isDuplicateResponse()
                ? "DUPLICATE000"
                : String.valueOf(ThreadLocalRandom.current().nextInt(100000, 999999));

        String paid = "FAILURE".equals(outcome) ? "N" : "Y";

        String hmacInput = String.join("|", pid, prn, itc, amt, bid, paid);
        String respHash = HmacUtil.calculateHmac(hmacInput, fedNet.getHmacRespKey());

        if (scenario.isInvalidHmac()) {
            respHash = "0".repeat(respHash.length());
        }

        StringBuilder respPlain = new StringBuilder();
        respPlain.append("AMT=").append(amt)
                .append("&BID=").append(bid)
                .append("&ITC=").append(itc)
                .append("&PRN=").append(prn)
                .append("&STATFLG=H")
                .append("&PID=").append(pid)
                .append("&PAID=").append(paid)
                .append("&RESP_HASH=").append(respHash);

        String failureCode = null, failureReason = null;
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

        if (scenario.isInvalidEncryption()) {
            char[] chars = encresp.toCharArray();
            chars[chars.length / 2] = chars[chars.length / 2] == 'A' ? 'B' : 'A';
            encresp = new String(chars);
        }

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
        response.put("invalidHmacApplied", scenario.isInvalidHmac());
        response.put("invalidEncryptionApplied", scenario.isInvalidEncryption());
        response.put("duplicateResponseApplied", scenario.isDuplicateResponse());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/verify")
    public Map<String, String> verify(@RequestBody VerifyRequest req) {

        SimulatorScenarioDto scenario = scenarioService.getScenario();

        if (scenario.getDelayMs() != null && scenario.getDelayMs() > 0) {
            try {
                Thread.sleep(scenario.getDelayMs());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        if (scenario.isDropResponse()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Simulated network drop during verification");
        }

        String plain = AesGcmUtil.decrypt(req.enc, fedNet.getAesKey(), req.iv);
        Map<String, String> params = QueryStringUtil.parse(plain);

        String pid = params.get("PID");
        String bid = params.get("BID");
        String prn = params.get("PRN");
        String itc = params.get("ITC");
        String amt = params.get("AMT");

        String verOutcome = scenario.getVerificationOutcome() == null ? "SUCCESS" : scenario.getVerificationOutcome();
        String verStatus = "FAILURE".equals(verOutcome) ? "F" : "S";

        String hmacInput = String.join("|", pid, prn, itc, amt, bid, verStatus);
        String respHash = HmacUtil.calculateHmac(hmacInput, fedNet.getHmacRespKey());

        if (scenario.isInvalidHmac()) {
            respHash = "0".repeat(respHash.length());
        }

        String respPlain = "PID=" + pid + "&BID=" + bid + "&PRN=" + prn + "&ITC=" + itc
                + "&AMT=" + amt + "&VER_STATUS=" + verStatus + "&RESP_HASH=" + respHash;

        if ("FAILURE".equals(verOutcome)) {
            String reason = scenario.getVerificationFailureReason();
            if (reason == null || reason.isBlank()) reason = "Simulated verification failure";
            respPlain += "&RESP_MSG=" + reason;
        }

        String responseIv = AesGcmUtil.generateIv();
        String encResponse = AesGcmUtil.encrypt(respPlain, fedNet.getAesKey(), responseIv);

        if (scenario.isInvalidEncryption()) {
            char[] chars = encResponse.toCharArray();
            chars[chars.length / 2] = chars[chars.length / 2] == 'A' ? 'B' : 'A';
            encResponse = new String(chars);
        }

        Map<String, String> response = new LinkedHashMap<>();
        response.put("enc", encResponse);
        response.put("iv", responseIv);
        return response;
    }
}