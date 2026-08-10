package com.example.billdesk.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.billdesk.entity.CallbackAttempt;

public interface CallbackAttemptRepository extends JpaRepository<CallbackAttempt, Long> {
	
	List<CallbackAttempt> findByTransactionIdOrderByAttemptNumberAsc(String transactionId);
	
}
