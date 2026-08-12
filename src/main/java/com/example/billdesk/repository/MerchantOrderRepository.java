package com.example.billdesk.repository;

import com.example.billdesk.entity.MerchantOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface MerchantOrderRepository extends JpaRepository<MerchantOrder, Long> {
    Optional<MerchantOrder> findByPrn(String prn);
}