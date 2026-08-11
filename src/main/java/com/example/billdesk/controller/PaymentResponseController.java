package com.example.billdesk.controller;

import com.example.billdesk.config.FedNetProperties;
import com.example.billdesk.dto.PaymentResponseDto;
import com.example.billdesk.repository.TransactionRepository;
import com.example.billdesk.utils.AesGcmUtil;
import com.example.billdesk.utils.HmacUtil;
import com.example.billdesk.utils.QueryStringUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/payment")
public class PaymentResponseController {

    @Autowired private TransactionRepository transactionRepository;
    @Autowired private FedNetProperties fedNet;

    @PostMapping("/process-response")
    public Map<String, Object> processResponse(@Valid @RequestBody PaymentResponseDto req) {

        String decrypted = AesGcmUtil.decrypt(req.getEncresp(), fedNet.getAesKey(), req.getIv());
        Map<String, String> params = QueryStringUtil.parse(decrypted);

        String pid = params.get("PID");
        String prn = params.get("PRN");
        String itc = params.get("ITC");
        String amt = params.get("AMT");
        String bid = params.get("BID");
        String paid = params.get("PAID");
        String respHash = params.get("RESP_HASH");

        String hmacInput = String.join("|", pid, prn, itc, amt, bid, paid);
        String computedHash = HmacUtil.calculateHmac(hmacInput, fedNet.getHmacRespKey());

        boolean hashValid = computedHash.equalsIgnoreCase(respHash);
        boolean paymentSuccess = hashValid && "Y".equalsIgnoreCase(paid);

        String prnKey = prn == null ? null : prn.trim();
        transactionRepository.findByPrn(prnKey).ifPresent(txn -> {
            txn.setBid(bid);
            txn.setPaymentResponseDecrypted(decrypted);
            txn.setPaymentResponseRespHash(respHash);
            txn.setPaymentResponseHashValid(hashValid);
            txn.setPaid(paid);
            txn.setPaymentResponseAt(LocalDateTime.now());
            transactionRepository.save(txn);
        });

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("decryptedString", decrypted);
        response.put("params", params);
        response.put("hmacInput", hmacInput);
        response.put("computedHash", computedHash);
        response.put("respHashFromBank", respHash);
        response.put("hashValid", hashValid);
        response.put("paymentSuccess", paymentSuccess);
        response.put("bid", bid); // <-- this is what verification/build-request will pull automatically
        return response;
    }
}