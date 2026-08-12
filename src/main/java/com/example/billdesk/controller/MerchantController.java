package com.example.billdesk.controller;

import com.example.billdesk.entity.MerchantOrder;
import com.example.billdesk.repository.MerchantOrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@RestController
@RequestMapping("/api/merchant")
public class MerchantController {

    @Autowired private MerchantOrderRepository merchantOrderRepository;
    @Autowired private RestTemplate restTemplate;

    private static final String PG_INITIATE_URL = "http://localhost:2030/api/pg/initiate";
    private static final String MERCHANT_NOTIFY_URL = "http://localhost:2030/api/merchant/notify";

    public static class CheckoutRequest { public String ITC, AMT; }

    /** Customer clicks "buy" -> merchant's own backend calls the PG to start payment. */
    @PostMapping("/checkout")
    public Map<String, Object> checkout(@RequestBody CheckoutRequest req) {
        String pid = "000" + ThreadLocalRandom.current().nextInt(100000, 999999);
        String prn = "TXN" + System.currentTimeMillis();

        MerchantOrder order = new MerchantOrder();
        order.setPrn(prn);
        order.setPid(pid);
        order.setItc(req.ITC);
        order.setAmt(req.AMT);
        order.setStatus("INITIATED");
        order.setCreatedAt(LocalDateTime.now());
        merchantOrderRepository.save(order);

        Map<String, String> pgReq = new LinkedHashMap<>();
        pgReq.put("PID", pid);
        pgReq.put("PRN", prn);
        pgReq.put("ITC", req.ITC);
        pgReq.put("AMT", req.AMT);
        pgReq.put("merchantNotifyUrl", MERCHANT_NOTIFY_URL);

        Map pgRes = restTemplate.postForObject(PG_INITIATE_URL, pgReq, Map.class);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("prn", prn);
        response.put("redirectUrl", pgRes.get("finalUrl")); // send the customer's browser here
        return response;
    }

    /** PG -> Merchant: this is the webhook. Only now does the merchant learn the outcome. */
    @PostMapping("/notify")
    public Map<String, String> notify(@RequestBody Map<String, String> payload) {
        merchantOrderRepository.findByPrn(payload.get("prn")).ifPresent(order -> {
            order.setStatus(payload.get("status"));
            order.setFailureReason(payload.get("failureReason"));
            order.setNotifiedAt(LocalDateTime.now());
            merchantOrderRepository.save(order);
        });
        return Map.of("ack", "true");
    }

    @GetMapping("/order/{prn}")
    public MerchantOrder getOrder(@PathVariable String prn) {
        return merchantOrderRepository.findByPrn(prn)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No such order"));
    }
}