package com.example.billdesk.controller;

import com.example.billdesk.config.FedNetProperties;
import com.example.billdesk.dto.PaymentRequestDto;
import com.example.billdesk.entity.Transaction;
import com.example.billdesk.repository.TransactionRepository;
import com.example.billdesk.utils.AesGcmUtil;
import com.example.billdesk.utils.HmacUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/payment")
public class PaymentRequestController {

    @Autowired private TransactionRepository transactionRepository;
    @Autowired private FedNetProperties fedNet;

    @PostMapping("/build-request")
    public Map<String, String> buildPaymentRequest(@Valid @RequestBody PaymentRequestDto req) {

        String hmacInput = (req.getACC_NO() != null && !req.getACC_NO().isBlank())
                ? String.join("|", req.getPID(), req.getPRN(), req.getITC(), req.getACC_NO(), req.getAMT())
                : String.join("|", req.getPID(), req.getPRN(), req.getITC(), req.getAMT());

        String hash = HmacUtil.calculateHmac(hmacInput, fedNet.getHmacKey());

        StringBuilder qs = new StringBuilder();
        qs.append("Action.ShoppingMall.Login.Init=Y")
          .append("&BankId=").append(fedNet.getBankId())
          .append("&MD=P")
          .append("&PID=").append(req.getPID())
          .append("&PRN=").append(req.getPRN())
          .append("&ITC=").append(req.getITC());

        if (req.getACC_NO() != null && !req.getACC_NO().isBlank()) {
            qs.append("&ACC_NO=").append(req.getACC_NO());
        }

        qs.append("&AMT=").append(req.getAMT())
          .append("&CRN=").append(req.getCrn())
          .append("&USER_LANG_ID=").append(req.getUserLangId())
          .append("&STATFLG=").append(req.getStatflg())
          .append("&UserType=").append(req.getUserType())
          .append("&AppType=").append(req.getAppType())
          .append("&CG=").append(req.getCg())
          .append("&RU=").append(req.getRU())
          .append("&HASH=").append(hash);

        String plainQueryString = qs.toString();

        String iv = (req.getIv() != null && !req.getIv().isBlank())
                ? req.getIv()
                : AesGcmUtil.generateIv();

        String enc = AesGcmUtil.encrypt(plainQueryString, fedNet.getAesKey(), iv);

        String finalUrl = fedNet.getBaseUrl()
                + "?PID=" + req.getPID()
                + "&IV=" + iv
                + "&enc=" + enc;

        Transaction txn = transactionRepository.findByPrn(req.getPRN()).orElse(new Transaction());
        txn.setPrn(req.getPRN());
        txn.setPid(req.getPID());
        txn.setItc(req.getITC());
        txn.setAmt(req.getAMT());
        txn.setAccNo(req.getACC_NO());
        txn.setReturnUrl(req.getRU());
        txn.setPaymentRequestHmacInput(hmacInput);
        txn.setPaymentRequestHash(hash);
        txn.setPaymentRequestPlainQs(plainQueryString);
        txn.setPaymentRequestIv(iv);
        txn.setPaymentRequestEnc(enc);
        txn.setPaymentRequestFinalUrl(finalUrl);
        txn.setPaymentRequestAt(LocalDateTime.now());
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
}