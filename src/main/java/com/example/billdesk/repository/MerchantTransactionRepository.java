package com.example.billdesk.repository;

import com.example.billdesk.entity.PgTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MerchantTransactionRepository extends JpaRepository<PgTransaction, Long> {
    Optional<PgTransaction> findByPrn(String prn);
}