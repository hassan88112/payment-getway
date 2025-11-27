package com.payment.gateway.gateway;

import com.payment.gateway.model.Transaction;

import java.math.BigDecimal;

public interface PaymentGateway {

    /**
     * Initialize payment and get redirect URL
     *
     * @param transaction The transaction to initialize payment for
     * @param amount      The payment amount
     * @param currency    The payment currency
     * @return Payment initialization result containing redirect URL and gateway transaction ID
     */
    PaymentInitializationResult initializePayment(Transaction transaction, BigDecimal amount, String currency);

    /**
     * Verify callback from payment gateway
     *
     * @param gatewayTransactionId The transaction ID from gateway
     * @param callbackData         The callback data from gateway
     * @return true if callback is valid, false otherwise
     */
    boolean verifyCallback(String gatewayTransactionId, Object callbackData);
}

