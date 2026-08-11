package com.example.billdesk.controller;

import com.example.billdesk.config.FedNetProperties;
import com.example.billdesk.dto.VerificationRequestDto;
import com.example.billdesk.dto.VerificationResponseDto;
import com.example.billdesk.entity.Transaction;
import com.example.billdesk.repository.TransactionRepository;
import com.example.billdesk.utils.AesGcmUtil;
import com.example.billdesk.utils.HmacUtil;
import com.example.billdesk.utils.QueryStringUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/verification")
public class VerificationController {

    @Autowired private TransactionRepository transactionRepository;
    @Autowired private FedNetProperties fedNet;

    @PostMapping("/build-request")
    public Map<String, String> buildVerificationRequest(@Valid @RequestBody VerificationRequestDto req) {

        Transaction txn = transactionRepository.findByPrn(req.getPRN())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No transaction found for PRN " + req.getPRN() + " — call /api/payment/build-request and /api/payment/process-response first"));

        if (txn.getBid() == null || txn.getBid().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "No BID stored for PRN " + req.getPRN() + " — call /api/payment/process-response first to capture BID from the bank");
        }

        String ru = (req.getRU() != null && !req.getRU().isBlank()) ? req.getRU() : txn.getReturnUrl();

        String hmacInput = String.join("|", txn.getPid(), txn.getBid(), req.getPRN(), txn.getItc(), txn.getAmt());
        String hash = HmacUtil.calculateHmac(hmacInput, fedNet.getVerifyHmacKey());

        String plainQueryString = "Action.ShoppingMall.Login.Init=Y"
                + "&BankId=" + fedNet.getBankId()
                + "&MD=V"
                + "&PID=" + txn.getPid()
                + "&BID=" + txn.getBid()
                + "&PRN=" + req.getPRN()
                + "&ITC=" + txn.getItc()
                + "&AMT=" + txn.getAmt()
                + "&CRN=INR&USER_LANG_ID=001&STATFLG=H&UserType=1&AppType=corporate&CG=Y"
                + "&RU=" + ru
                + "&HASH=" + hash;

        String iv = (req.getIv() != null && !req.getIv().isBlank())
                ? req.getIv()
                : AesGcmUtil.generateIv();

        String enc = AesGcmUtil.encrypt(plainQueryString, fedNet.getAesKey(), iv);

        String finalUrl = fedNet.getBaseUrl()
                + "?PID=" + txn.getPid()
                + "&IV=" + iv
                + "&enc=" + enc;

        txn.setVerificationRequestHmacInput(hmacInput);
        txn.setVerificationRequestHash(hash);
        txn.setVerificationRequestPlainQs(plainQueryString);
        txn.setVerificationRequestIv(iv);
        txn.setVerificationRequestEnc(enc);
        txn.setVerificationRequestFinalUrl(finalUrl);
        txn.setVerificationRequestAt(LocalDateTime.now());
        transactionRepository.save(txn);

        Map<String, String> response = new LinkedHashMap<>();
        response.put("hmacInput", hmacInput);
        response.put("hash", hash);
        response.put("plainQueryString", plainQueryString);
        response.put("iv", iv);
        response.put("enc", enc);
        response.put("finalUrl", finalUrl);
        return response;
    }

    @PostMapping("/process-response")
    public Map<String, Object> processVerificationResponse(@Valid @RequestBody VerificationResponseDto req) {

        String decrypted = AesGcmUtil.decrypt(req.getEnc(), fedNet.getAesKey(), req.getIv());
        Map<String, String> params = QueryStringUtil.parse(decrypted);

        String pid = params.get("PID");
        String bid = params.get("BID");
        String prn = params.get("PRN");
        String itc = params.get("ITC");
        String amt = params.get("AMT");
        String verStatus = params.get("VER_STATUS");
        String respHash = params.get("RESP_HASH");

        String hmacInput = String.join("|", pid, prn, itc, amt, bid, verStatus);
        String computedHash = HmacUtil.calculateHmac(hmacInput, fedNet.getHmacRespKey());

        boolean hashValid = computedHash.equalsIgnoreCase(respHash);
        boolean verificationSuccess = hashValid && "S".equalsIgnoreCase(verStatus);

        String prnKey = prn == null ? null : prn.trim();
        transactionRepository.findByPrn(prnKey).ifPresent(txn -> {
            txn.setVerificationResponseDecrypted(decrypted);
            txn.setVerificationResponseRespHash(respHash);
            txn.setVerificationResponseHashValid(hashValid);
            txn.setVerStatus(verStatus);
            txn.setVerificationResponseAt(LocalDateTime.now());
            transactionRepository.save(txn);
        });

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("decryptedString", decrypted);
        response.put("params", params);
        response.put("hmacInput", hmacInput);
        response.put("computedHash", computedHash);
        response.put("respHashFromBank", respHash);
        response.put("hashValid", hashValid);
        response.put("verificationSuccess", verificationSuccess);
        return response;
    }
}