package com.example.billdesk.controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import com.example.billdesk.dto.PaymentRequestHmacDto;
import com.example.billdesk.utils.HmacUtil;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/hmac")
public class HmacController {

    @PostMapping("/payment-request")
    public Map<String, String> paymentRequestHmac(@Valid @RequestBody PaymentRequestHmacDto req) {

        // Build pipe-separated input1 per doc: with/without ACC_NO
        String input1 = (req.getACC_NO() != null && !req.getACC_NO().isBlank())
                ? String.join("|", req.getPID(), req.getPRN(), req.getITC(), req.getACC_NO(), req.getAMT())
                : String.join("|", req.getPID(), req.getPRN(), req.getITC(), req.getAMT());

        String hash = HmacUtil.calculateHmac(input1, req.getKey());

        Map<String, String> response = new LinkedHashMap<>();
        response.put("input1", input1);
        response.put("hash", hash);
        return response;
    }
}