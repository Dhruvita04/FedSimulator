//package com.example.billdesk.controller;
//
//import com.example.billdesk.entity.PgTransaction;
//import com.example.billdesk.repository.BankResponseRepository;
//import com.example.billdesk.repository.MerchantTransactionRepository;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.LinkedHashMap;
//import java.util.List;
//import java.util.Map;
//
//@RestController
//@RequestMapping("/api/transactions")
//public class TransactionLookupController {
//
//    @Autowired private MerchantTransactionRepository merchantTransactionRepository;
//    @Autowired private BankResponseRepository bankResponseRepository;
//
//    /** Full picture for one PRN: the merchant's requests + every bank response received. */
//    @GetMapping("/{prn}")
//    public ResponseEntity<Map<String, Object>> getByPrn(@PathVariable String prn) {
//        return merchantTransactionRepository.findByPrn(prn)
//                .map(txn -> {
//                    Map<String, Object> combined = new LinkedHashMap<>();
//                    combined.put("merchant", txn);
//                    combined.put("bankResponses", bankResponseRepository.findByMerchantTransactionPrn(prn));
//                    return ResponseEntity.ok(combined);
//                })
//                .orElseGet(() -> ResponseEntity.notFound().build());
//    }
//
//    @GetMapping("/merchant")
//    public List<PgTransaction> getAllMerchantTransactions() {
//        return merchantTransactionRepository.findAll();
//    }
//
//    @GetMapping("/bank-responses")
//    public List<?> getAllBankResponses() {
//        return bankResponseRepository.findAll();
//    }
//}