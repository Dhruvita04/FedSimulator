//package com.example.billdesk.repository;
//
//import static org.junit.jupiter.api.Assertions.assertTrue;
//
//import org.junit.jupiter.api.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//
//import com.example.billdesk.entity.Transaction;
//
//@SpringBootTest
//class TransactionRepositoryTest {
//
//    @Autowired
//    private TransactionRepository repository;
//
//    @Test
//    void shouldSaveTransaction() {
//
//        Transaction tx = new Transaction();
//
//        tx.setTransactionId("TXN001");
//        tx.setCurrency("INR");
//
//        repository.save(tx);
//
//        assertTrue(
//            repository.findByTransactionId("TXN001").isPresent()
//        );
//    }
//}