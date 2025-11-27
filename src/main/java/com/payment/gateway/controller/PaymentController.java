package com.payment.gateway.controller;

import com.payment.gateway.dto.PaymentInitiationRequest;
import com.payment.gateway.dto.PaymentInitiationResponse;
import com.payment.gateway.dto.TransactionStatusResponse;
import com.payment.gateway.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
@Tag(name = "Payment", description = "Payment processing endpoints")
@Slf4j
public class PaymentController {

    private final TransactionService transactionService;

    public PaymentController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/initiate")
    @Operation(
        summary = "Initiate a payment", 
        description = "Creates a payment transaction and returns a redirect URL to the payment gateway. " +
                      "Egypt (EG) uses Paymob, other countries use Stripe."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Payment initiated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
        @ApiResponse(responseCode = "404", description = "User, product, or country not found"),
        @ApiResponse(responseCode = "502", description = "Payment gateway error")
    })
    public ResponseEntity<PaymentInitiationResponse> initiatePayment(
            @Valid @RequestBody PaymentInitiationRequest request) {
        
        log.info("Received payment initiation request: {}", request);
        
        PaymentInitiationResponse response = transactionService.initiatePayment(
                request.getUserId(),
                request.getProductId(),
                request.getCountryIsoCode()
        );
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/transaction/{transactionId}")
    @Operation(
        summary = "Get transaction status", 
        description = "Retrieves the current status and details of a payment transaction"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Transaction found"),
        @ApiResponse(responseCode = "404", description = "Transaction not found")
    })
    public ResponseEntity<TransactionStatusResponse> getTransactionStatus(
            @Parameter(description = "Transaction ID", required = true)
            @PathVariable Long transactionId) {
        
        log.info("Fetching transaction status for ID: {}", transactionId);
        
        TransactionStatusResponse response = transactionService.getTransactionStatus(transactionId);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userId}/transactions")
    @Operation(
        summary = "Get user transactions", 
        description = "Retrieves all payment transactions for a specific user"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Transactions retrieved successfully"),
        @ApiResponse(responseCode = "404", description = "User not found")
    })
    public ResponseEntity<List<TransactionStatusResponse>> getUserTransactions(
            @Parameter(description = "User ID", required = true)
            @PathVariable Long userId) {
        
        log.info("Fetching transactions for user ID: {}", userId);
        
        List<TransactionStatusResponse> transactions = transactionService.getUserTransactions(userId);
        
        return ResponseEntity.ok(transactions);
    }

    @PostMapping("/callback/stripe")
    @Operation(
        summary = "Stripe webhook callback", 
        description = "Handles payment status updates from Stripe"
    )
    public ResponseEntity<Void> handleStripeCallback(@RequestBody String payload) {
        log.info("Received Stripe callback");
        // TODO: Implement Stripe webhook verification and processing
        // This will parse the payload, verify the signature, and update transaction status
        return ResponseEntity.ok().build();
    }

    @PostMapping("/callback/paymob")
    @Operation(
        summary = "Paymob webhook callback", 
        description = "Handles payment status updates from Paymob"
    )
    public ResponseEntity<Void> handlePaymobCallback(@RequestBody String payload) {
        log.info("Received Paymob callback");
        // TODO: Implement Paymob webhook verification and processing
        // This will parse the payload, verify the HMAC, and update transaction status
        return ResponseEntity.ok().build();
    }
}



