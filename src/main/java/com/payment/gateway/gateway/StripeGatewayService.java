package com.payment.gateway.gateway;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.payment.gateway.config.GatewayConfig;
import com.payment.gateway.model.Transaction;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.Base64;

@Service
@Slf4j
public class StripeGatewayService implements PaymentGateway {

    private final RestTemplate restTemplate;
    private final GatewayConfig gatewayConfig;
    private final ObjectMapper objectMapper;

    public StripeGatewayService(RestTemplate restTemplate, GatewayConfig gatewayConfig) {
        this.restTemplate = restTemplate;
        this.gatewayConfig = gatewayConfig;
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public PaymentInitializationResult initializePayment(Transaction transaction, BigDecimal amount, String currency) {
        log.info("Initializing Stripe payment for transaction ID: {}", transaction.getId());

        try {
            // Get and validate secret key
            String secretKey = gatewayConfig.getStripe().getSecretKey();
            if (secretKey == null || secretKey.trim().isEmpty()) {
                log.error("Stripe secret key is not configured");
                return PaymentInitializationResult.builder()
                        .success(false)
                        .errorMessage("Stripe secret key is not configured")
                        .build();
            }
            
            // Trim any whitespace from the key
            secretKey = secretKey.trim();
            
            // Log key format for debugging (mask most of the key for security)
            if (secretKey.length() > 10) {
                log.debug("Using Stripe key starting with: {}...", secretKey.substring(0, 10));
            }
            
            // Use Checkout Sessions instead of Payment Intents for proper redirect URL
            String url = gatewayConfig.getStripe().getApiUrl() + "/checkout/sessions";

            // Convert amount to cents (Stripe requires amount in smallest currency unit)
            long amountInCents = amount.multiply(BigDecimal.valueOf(100)).longValue();

            // Prepare headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
            headers.set("Authorization", "Bearer " + secretKey);

            // Prepare body for Checkout Session (form-urlencoded format)
            MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
            body.add("mode", "payment");
            body.add("success_url", "http://localhost:8080/payment/success?session_id={CHECKOUT_SESSION_ID}");
            body.add("cancel_url", "http://localhost:8080/payment/cancel");
            
            // Add line items
            body.add("line_items[0][price_data][currency]", currency.toLowerCase());
            body.add("line_items[0][price_data][unit_amount]", String.valueOf(amountInCents));
            body.add("line_items[0][price_data][product_data][name]", transaction.getProduct().getName());
            body.add("line_items[0][price_data][product_data][description]", 
                    transaction.getProduct().getDescription() != null ? transaction.getProduct().getDescription() : "Payment for " + transaction.getProduct().getName());
            body.add("line_items[0][quantity]", "1");
            
            // Add metadata
            body.add("metadata[user_id]", transaction.getUser().getId().toString());
            body.add("metadata[product_id]", transaction.getProduct().getId().toString());
            body.add("metadata[transaction_id]", transaction.getId().toString());
            body.add("client_reference_id", transaction.getId().toString());

            HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);

            // Make the API call
            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    request,
                    String.class
            );

            // Parse response
            if (response.getStatusCode() == HttpStatus.OK || response.getStatusCode() == HttpStatus.CREATED) {
                JsonNode jsonNode = objectMapper.readTree(response.getBody());
                String sessionId = jsonNode.get("id").asText();
                String checkoutUrl = jsonNode.get("url").asText();

                log.info("Stripe checkout session created successfully. Session ID: {}", sessionId);

                return PaymentInitializationResult.builder()
                        .success(true)
                        .gatewayTransactionId(sessionId)
                        .redirectUrl(checkoutUrl)
                        .build();
            } else {
                log.error("Stripe API returned non-OK status: {}", response.getStatusCode());
                return PaymentInitializationResult.builder()
                        .success(false)
                        .errorMessage("Stripe API error: " + response.getStatusCode())
                        .build();
            }

        } catch (Exception e) {
            log.error("Error initializing Stripe payment", e);
            return PaymentInitializationResult.builder()
                    .success(false)
                    .errorMessage("Failed to initialize Stripe payment: " + e.getMessage())
                    .build();
        }
    }

    @Override
    public boolean verifyCallback(String gatewayTransactionId, Object callbackData) {
        // Implement Stripe webhook signature verification here
        // For now, returning true - in production, verify the webhook signature
        log.info("Verifying Stripe callback for transaction: {}", gatewayTransactionId);
        return true;
    }
}

