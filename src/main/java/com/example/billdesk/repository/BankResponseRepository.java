package com.example.billdesk.repository;

import com.example.billdesk.entity.BankResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BankResponseRepository extends JpaRepository<BankResponse, Long> {
    List<BankResponse> findByPgTransactionPrn(String prn);
}