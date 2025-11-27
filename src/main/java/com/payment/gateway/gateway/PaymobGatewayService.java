package com.payment.gateway.gateway;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.payment.gateway.config.GatewayConfig;
import com.payment.gateway.model.Transaction;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;

@Service
@Slf4j
public class PaymobGatewayService implements PaymentGateway {

    private final RestTemplate restTemplate;
    private final GatewayConfig gatewayConfig;
    private final ObjectMapper objectMapper;

    public PaymobGatewayService(RestTemplate restTemplate, GatewayConfig gatewayConfig) {
        this.restTemplate = restTemplate;
        this.gatewayConfig = gatewayConfig;
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public PaymentInitializationResult initializePayment(Transaction transaction, BigDecimal amount, String currency) {
        log.info("Initializing Paymob payment for transaction ID: {}", transaction.getId());

        try {
            // Step 1: Get authentication token
            String authToken = getAuthToken();
            if (authToken == null) {
                return PaymentInitializationResult.builder()
                        .success(false)
                        .errorMessage("Failed to get Paymob auth token")
                        .build();
            }

            // Step 2: Create order
            Long orderId = createOrder(authToken, amount, currency, transaction);
            if (orderId == null) {
                return PaymentInitializationResult.builder()
                        .success(false)
                        .errorMessage("Failed to create Paymob order")
                        .build();
            }

            // Step 3: Create payment key
            String paymentKey = createPaymentKey(authToken, orderId, amount, currency, transaction);
            if (paymentKey == null) {
                return PaymentInitializationResult.builder()
                        .success(false)
                        .errorMessage("Failed to create Paymob payment key")
                        .build();
            }

            // Step 4: Build iframe URL
            String iframeUrl = String.format(
                    "https://accept.paymob.com/api/acceptance/iframes/%s?payment_token=%s",
                    gatewayConfig.getPaymob().getIframeId(),
                    paymentKey
            );

            log.info("Paymob payment initialized successfully. Order ID: {}", orderId);

            return PaymentInitializationResult.builder()
                    .success(true)
                    .gatewayTransactionId(orderId.toString())
                    .redirectUrl(iframeUrl)
                    .build();

        } catch (Exception e) {
            log.error("Error initializing Paymob payment", e);
            return PaymentInitializationResult.builder()
                    .success(false)
                    .errorMessage("Failed to initialize Paymob payment: " + e.getMessage())
                    .build();
        }
    }

    private String getAuthToken() {
        try {
            String url = gatewayConfig.getPaymob().getApiUrl() + "/auth/tokens";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            ObjectNode body = objectMapper.createObjectNode();
            body.put("api_key", gatewayConfig.getPaymob().getApiKey());

            HttpEntity<String> request = new HttpEntity<>(body.toString(), headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    request,
                    String.class
            );

            if (response.getStatusCode() == HttpStatus.OK || response.getStatusCode() == HttpStatus.CREATED) {
                JsonNode jsonNode = objectMapper.readTree(response.getBody());
                String token = jsonNode.get("token").asText();
                log.debug("Paymob auth token obtained successfully");
                return token;
            }

        } catch (Exception e) {
            log.error("Error getting Paymob auth token", e);
        }
        return null;
    }

    private Long createOrder(String authToken, BigDecimal amount, String currency, Transaction transaction) {
        try {
            String url = gatewayConfig.getPaymob().getApiUrl() + "/ecommerce/orders";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // Convert amount to cents
            long amountInCents = amount.multiply(BigDecimal.valueOf(100)).longValue();

            ObjectNode body = objectMapper.createObjectNode();
            body.put("auth_token", authToken);
            body.put("amount_cents", String.valueOf(amountInCents));
            body.put("currency", currency);

            // Add items array
            ArrayNode items = objectMapper.createArrayNode();
            ObjectNode item = objectMapper.createObjectNode();
            item.put("name", transaction.getProduct().getName());
            item.put("amount_cents", String.valueOf(amountInCents));
            item.put("description", "Payment for " + transaction.getProduct().getName());
            item.put("quantity", 1);
            items.add(item);
            body.set("items", items);

            HttpEntity<String> request = new HttpEntity<>(body.toString(), headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    request,
                    String.class
            );

            if (response.getStatusCode() == HttpStatus.OK || response.getStatusCode() == HttpStatus.CREATED) {
                JsonNode jsonNode = objectMapper.readTree(response.getBody());
                Long orderId = jsonNode.get("id").asLong();
                log.debug("Paymob order created successfully. Order ID: {}", orderId);
                return orderId;
            }

        } catch (Exception e) {
            log.error("Error creating Paymob order", e);
        }
        return null;
    }

    private String createPaymentKey(String authToken, Long orderId, BigDecimal amount, String currency, Transaction transaction) {
        try {
            String url = gatewayConfig.getPaymob().getApiUrl() + "/acceptance/payment_keys";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // Convert amount to cents
            long amountInCents = amount.multiply(BigDecimal.valueOf(100)).longValue();

            ObjectNode body = objectMapper.createObjectNode();
            body.put("auth_token", authToken);
            body.put("amount_cents", String.valueOf(amountInCents));
            body.put("expiration", 3600);
            body.put("order_id", orderId.toString());
            body.put("currency", currency);
            body.put("integration_id", gatewayConfig.getPaymob().getIntegrationId());

            // Add billing data
            ObjectNode billingData = objectMapper.createObjectNode();
            billingData.put("email", transaction.getUser().getEmail());
            billingData.put("first_name", transaction.getUser().getName().split(" ")[0]);
            billingData.put("last_name", transaction.getUser().getName().contains(" ") 
                    ? transaction.getUser().getName().substring(transaction.getUser().getName().indexOf(" ") + 1) 
                    : transaction.getUser().getName());
            billingData.put("phone_number", "+201000000000"); // Default phone number
            
            // Required address fields for Paymob
            billingData.put("apartment", "NA");
            billingData.put("floor", "NA");
            billingData.put("street", "NA");
            billingData.put("building", "NA");
            billingData.put("shipping_method", "NA");
            billingData.put("postal_code", "NA");
            billingData.put("city", transaction.getCountry().getName());
            billingData.put("country", transaction.getCountry().getIsoCode());
            billingData.put("state", "NA");
            
            body.set("billing_data", billingData);

            HttpEntity<String> request = new HttpEntity<>(body.toString(), headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    request,
                    String.class
            );

            if (response.getStatusCode() == HttpStatus.OK || response.getStatusCode() == HttpStatus.CREATED) {
                JsonNode jsonNode = objectMapper.readTree(response.getBody());
                String paymentKey = jsonNode.get("token").asText();
                log.debug("Paymob payment key created successfully");
                return paymentKey;
            }

        } catch (Exception e) {
            log.error("Error creating Paymob payment key", e);
        }
        return null;
    }

    @Override
    public boolean verifyCallback(String gatewayTransactionId, Object callbackData) {
        // Implement Paymob callback verification here
        // For now, returning true - in production, verify the HMAC signature
        log.info("Verifying Paymob callback for order: {}", gatewayTransactionId);
        return true;
    }
}

