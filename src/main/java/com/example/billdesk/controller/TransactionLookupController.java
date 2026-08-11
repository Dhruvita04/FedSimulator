package com.example.billdesk.controller;

import com.example.billdesk.entity.Transaction;
import com.example.billdesk.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionLookupController {

    @Autowired
    private TransactionRepository transactionRepository;

    @GetMapping("/{prn}")
    public ResponseEntity<Transaction> getByPrn(@PathVariable String prn) {
        return transactionRepository.findByPrn(prn)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public List<Transaction> getAll() {
        return transactionRepository.findAll();
    }
}