<<<<<<< HEAD
package com.example.billdesk.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.billdesk.entity.CallbackAttempt;

public interface CallbackAttemptRepository extends JpaRepository<CallbackAttempt, Long> {
	
	List<CallbackAttempt> findByTransactionIdOrderByAttemptNumberAsc(String transactionId);
	
}
=======
package com.example.billdesk.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.billdesk.entity.CallbackAttempt;

public interface CallbackAttemptRepository extends JpaRepository<CallbackAttempt, Long> {
	
	List<CallbackAttempt> findByTransactionIdOrderByAttemptNumberAsc(String transactionId);
	
}
>>>>>>> c3eaa7342b3770b8449f0466b5f2012e203713c4
