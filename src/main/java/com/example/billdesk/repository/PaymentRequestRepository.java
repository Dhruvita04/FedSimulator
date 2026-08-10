package com.example.billdesk.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.billdesk.entity.PaymentRequest;

public interface PaymentRequestRepository extends JpaRepository<PaymentRequest, Long>{

}
