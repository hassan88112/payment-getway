package com.payment.gateway.repository;

import com.payment.gateway.model.Transaction;
import com.payment.gateway.model.enums.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    
    Optional<Transaction> findByGatewayTransactionId(String gatewayTransactionId);
    
    List<Transaction> findByUserId(Long userId);
    
    List<Transaction> findByStatus(TransactionStatus status);
}

