package com.payment.gateway.gateway;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentInitializationResult {

    private String redirectUrl;
    private String gatewayTransactionId;
    private boolean success;
    private String errorMessage;
}

