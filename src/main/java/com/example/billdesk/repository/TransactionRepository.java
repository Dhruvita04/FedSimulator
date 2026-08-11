<<<<<<< HEAD
package com.example.billdesk.repository;

import com.example.billdesk.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    Optional<Transaction> findByPrn(String prn);
}
=======
package com.example.billdesk.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.billdesk.entity.Transaction;
import java.util.List;


public interface TransactionRepository extends JpaRepository<Transaction, Long> {
	
	Optional<Transaction> findByTransactionId(String transactionId);

}
>>>>>>> c3eaa7342b3770b8449f0466b5f2012e203713c4
