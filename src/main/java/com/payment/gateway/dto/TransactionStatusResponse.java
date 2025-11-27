package com.payment.gateway.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionStatusResponse {

    private Long id;
    private Long userId;
    private String userName;
    private Long productId;
    private String productName;
    private BigDecimal amount;
    private String currency;
    private String status;
    private String gateway;
    private String gatewayTransactionId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

