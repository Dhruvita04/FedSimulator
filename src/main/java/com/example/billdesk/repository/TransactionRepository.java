package com.example.billdesk.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.billdesk.entity.Transaction;
import java.util.List;


public interface TransactionRepository extends JpaRepository<Transaction, Long> {
	
	Optional<Transaction> findByTransactionId(String transactionId);

}
