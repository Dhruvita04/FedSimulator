package com.example.billdesk.controller;

import com.example.billdesk.config.FedNetProperties;
import com.example.billdesk.entity.BankResponse;
import com.example.billdesk.entity.PgTransaction;
import com.example.billdesk.entity.ResponseType;
import com.example.billdesk.repository.BankResponseRepository;
import com.example.billdesk.repository.PgTransactionRepository;
import com.example.billdesk.utils.AesGcmUtil;
import com.example.billdesk.utils.HmacUtil;
import com.example.billdesk.utils.QueryStringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/pg")
public class PgController {

    @Autowired private PgTransactionRepository pgTransactionRepository;
    @Autowired private BankResponseRepository bankResponseRepository;
    @Autowired private FedNetProperties fedNet;
    @Autowired private RestTemplate restTemplate;

    private static final String PG_CALLBACK_URL = "http://localhost:2030/api/pg/bank-callback";
    private static final String MOCK_BANK_VERIFY_URL = "http://localhost:2030/api/mock-bank/verify";

    public static class InitiateRequest {
        public String PID, PRN, ITC, AMT, merchantNotifyUrl;
    }

    /** 1) Merchant -> PG: "please build me a request to send this customer to the bank" */
    @PostMapping("/initiate")
    public Map<String, Object> initiate(@RequestBody InitiateRequest req) {

        String hmacInput = String.join("|", req.PID, req.PRN, req.ITC, req.AMT);
        String hash = HmacUtil.calculateHmac(hmacInput, fedNet.getHmacKey());

        // RU points back to the PG, not the merchant — the bank calls the PG directly.
        String plainQueryString = "Action.ShoppingMall.Login.Init=Y"
                + "&BankId=" + fedNet.getBankId()
                + "&MD=P&PID=" + req.PID + "&PRN=" + req.PRN + "&ITC=" + req.ITC
                + "&AMT=" + req.AMT
                + "&CRN=INR&USER_LANG_ID=001&STATFLG=H&UserType=1&AppType=corporate&CG=Y"
                + "&RU=" + PG_CALLBACK_URL
                + "&HASH=" + hash;

        String iv = AesGcmUtil.generateIv();
        String enc = AesGcmUtil.encrypt(plainQueryString, fedNet.getAesKey(), iv);
        String finalUrl = fedNet.getBaseUrl() + "?PID=" + req.PID + "&IV=" + iv + "&enc=" + enc;

        PgTransaction txn = pgTransactionRepository.findByPrn(req.PRN).orElse(new PgTransaction());
        txn.setPrn(req.PRN);
        txn.setPid(req.PID);
        txn.setItc(req.ITC);
        txn.setAmt(req.AMT);
        txn.setMerchantNotifyUrl(req.merchantNotifyUrl);
        txn.setPaymentRequestHmacInput(hmacInput);
        txn.setPaymentRequestHash(hash);
        txn.setPaymentRequestPlainQs(plainQueryString);
        txn.setPaymentRequestIv(iv);
        txn.setPaymentRequestEnc(enc);
        txn.setPaymentRequestFinalUrl(finalUrl);
        txn.setPaymentRequestAt(LocalDateTime.now());
        txn.setFinalStatus("INITIATED");
        pgTransactionRepository.save(txn);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("prn", req.PRN);
        response.put("finalUrl", finalUrl); // merchant redirects the customer's browser here
        return response;
    }

    public static class BankCallbackRequest { public String encresp, iv; }

    /** 2) Bank -> PG: the bank's encrypted payment response lands here directly, not at the merchant. */
    @PostMapping("/bank-callback")
    public Map<String, Object> bankCallback(@RequestBody BankCallbackRequest req) {

        String decrypted = AesGcmUtil.decrypt(req.encresp, fedNet.getAesKey(), req.iv);
        Map<String, String> params = QueryStringUtil.parse(decrypted);

        String pid = params.get("PID"), prn = params.get("PRN").trim(), itc = params.get("ITC");
        String amt = params.get("AMT"), bid = params.get("BID"), paid = params.get("PAID");
        String respHash = params.get("RESP_HASH");

        String hmacInput = String.join("|", pid, prn, itc, amt, bid, paid);
        String computedHash = HmacUtil.calculateHmac(hmacInput, fedNet.getHmacRespKey());
        boolean hashValid = computedHash.equalsIgnoreCase(respHash);

        PgTransaction txn = pgTransactionRepository.findByPrn(prn)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown PRN " + prn));
        txn.setBid(bid);

        BankResponse payResp = new BankResponse();
        payResp.setPgTransaction(txn);
        payResp.setResponseType(ResponseType.PAYMENT_RESPONSE);
        payResp.setEncryptedPayload(req.encresp);
        payResp.setIv(req.iv);
        payResp.setDecryptedPayload(decrypted);
        payResp.setRespHash(respHash);
        payResp.setComputedHash(computedHash);
        payResp.setHashValid(hashValid);
        payResp.setBid(bid);
        payResp.setPaid(paid);
        payResp.setReceivedAt(LocalDateTime.now());
        bankResponseRepository.save(payResp);

        if (!hashValid || !"Y".equalsIgnoreCase(paid)) {
            txn.setFinalStatus("FAILED");
            txn.setFailureReason(!hashValid ? "HASH_MISMATCH" : "BANK_DECLINED");
            pgTransactionRepository.save(txn);
            notifyMerchant(txn);
            return Map.of("received", true, "status", txn.getFinalStatus());
        }

        // 3) PG -> Bank: verify, before trusting the callback
        String verHmacInput = String.join("|", pid, bid, prn, itc, amt);
        String verHash = HmacUtil.calculateHmac(verHmacInput, fedNet.getVerifyHmacKey());
        String verPlain = "Action.ShoppingMall.Login.Init=Y&BankId=" + fedNet.getBankId()
                + "&MD=V&PID=" + pid + "&BID=" + bid + "&PRN=" + prn + "&ITC=" + itc + "&AMT=" + amt
                + "&CRN=INR&USER_LANG_ID=001&STATFLG=H&UserType=1&AppType=corporate&CG=Y"
                + "&RU=" + PG_CALLBACK_URL + "&HASH=" + verHash;
        String verIv = AesGcmUtil.generateIv();
        String verEnc = AesGcmUtil.encrypt(verPlain, fedNet.getAesKey(), verIv);

        txn.setVerificationRequestHmacInput(verHmacInput);
        txn.setVerificationRequestHash(verHash);
        txn.setVerificationRequestPlainQs(verPlain);
        txn.setVerificationRequestIv(verIv);
        txn.setVerificationRequestEnc(verEnc);
        txn.setVerificationRequestAt(LocalDateTime.now());

        // 4) Bank -> PG: verification response (server-to-server call to the mock bank)
        Map<String, String> verifyBody = Map.of("enc", verEnc, "iv", verIv, "scenario", "SUCCESS");
        Map verifyResp = restTemplate.postForObject(MOCK_BANK_VERIFY_URL, verifyBody, Map.class);
        String bankVerEnc = (String) verifyResp.get("enc");
        String bankVerIv = (String) verifyResp.get("iv");

        String verDecrypted = AesGcmUtil.decrypt(bankVerEnc, fedNet.getAesKey(), bankVerIv);
        Map<String, String> verParams = QueryStringUtil.parse(verDecrypted);
        String verStatus = verParams.get("VER_STATUS");
        String verRespHash = verParams.get("RESP_HASH");
        String verComputedHash = HmacUtil.calculateHmac(
                String.join("|", verParams.get("PID"), verParams.get("PRN"), verParams.get("ITC"),
                        verParams.get("AMT"), verParams.get("BID"), verStatus),
                fedNet.getHmacRespKey());
        boolean verHashValid = verComputedHash.equalsIgnoreCase(verRespHash);

        BankResponse verResp = new BankResponse();
        verResp.setPgTransaction(txn);
        verResp.setResponseType(ResponseType.VERIFICATION_RESPONSE);
        verResp.setEncryptedPayload(bankVerEnc);
        verResp.setIv(bankVerIv);
        verResp.setDecryptedPayload(verDecrypted);
        verResp.setRespHash(verRespHash);
        verResp.setComputedHash(verComputedHash);
        verResp.setHashValid(verHashValid);
        verResp.setBid(bid);
        verResp.setVerStatus(verStatus);
        verResp.setReceivedAt(LocalDateTime.now());
        bankResponseRepository.save(verResp);

        // 5) PG decides final status, only now
        if (verHashValid && "S".equalsIgnoreCase(verStatus)) {
            txn.setFinalStatus("SUCCESS");
        } else {
            txn.setFinalStatus("FAILED");
            txn.setFailureReason(!verHashValid ? "VERIFICATION_HASH_MISMATCH" : "VERIFICATION_FAILED");
        }
        pgTransactionRepository.save(txn);

        // 6) PG -> Merchant: notify with the final result
        notifyMerchant(txn);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("received", true);
        response.put("finalStatus", txn.getFinalStatus());
        return response;
    }

    private void notifyMerchant(PgTransaction txn) {
        if (txn.getMerchantNotifyUrl() == null || txn.getMerchantNotifyUrl().isBlank()) return;
        try {
            Map<String, String> payload = new LinkedHashMap<>();
            payload.put("prn", txn.getPrn());
            payload.put("status", txn.getFinalStatus());
            payload.put("failureReason", txn.getFailureReason());
            restTemplate.postForObject(txn.getMerchantNotifyUrl(), payload, Map.class);
            txn.setMerchantNotifiedAt(LocalDateTime.now());
            pgTransactionRepository.save(txn);
        } catch (Exception e) {
            // in production: retry/queue — logged here for visibility only
            System.err.println("Failed to notify merchant: " + e.getMessage());
        }
    }

    @GetMapping("/status/{prn}")
    public PgTransaction status(@PathVariable String prn) {
        return pgTransactionRepository.findByPrn(prn)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown PRN " + prn));
    }
}