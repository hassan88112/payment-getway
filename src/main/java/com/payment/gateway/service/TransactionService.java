package com.payment.gateway.service;

import com.payment.gateway.dto.PaymentInitiationResponse;
import com.payment.gateway.dto.TransactionStatusResponse;
import com.payment.gateway.exception.PaymentGatewayException;
import com.payment.gateway.exception.ResourceNotFoundException;
import com.payment.gateway.gateway.GatewayFactory;
import com.payment.gateway.gateway.PaymentGateway;
import com.payment.gateway.gateway.PaymentInitializationResult;
import com.payment.gateway.model.*;
import com.payment.gateway.model.enums.TransactionStatus;
import com.payment.gateway.repository.*;
import com.payment.gateway.service.PricingService.PriceResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final CountryRepository countryRepository;
    private final PricingService pricingService;
    private final GatewayFactory gatewayFactory;

    public TransactionService(
            TransactionRepository transactionRepository,
            UserRepository userRepository,
            ProductRepository productRepository,
            CountryRepository countryRepository,
            PricingService pricingService,
            GatewayFactory gatewayFactory) {
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.countryRepository = countryRepository;
        this.pricingService = pricingService;
        this.gatewayFactory = gatewayFactory;
    }

    @Transactional
    public PaymentInitiationResponse initiatePayment(Long userId, Long productId, String countryIsoCode) {
        log.info("Initiating payment - User ID: {}, Product ID: {}, Country ISO: {}", userId, productId, countryIsoCode);

        // Fetch entities
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
        
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + productId));
        
        Country country = countryRepository.findByIsoCode(countryIsoCode.toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Country not found with ISO code: " + countryIsoCode));

        // Calculate price
        PriceResult priceResult = pricingService.calculatePrice(product, country);
        log.info("Price calculated: {} {}", priceResult.getAmount(), priceResult.getCurrency());

        // Create transaction record
        Transaction transaction = new Transaction();
        transaction.setUser(user);
        transaction.setProduct(product);
        transaction.setCountry(country);
        transaction.setAmount(priceResult.getAmount());
        transaction.setCurrency(priceResult.getCurrency());
        transaction.setStatus(TransactionStatus.PENDING);
        transaction.setGateway(country.getGateway());

        // Save transaction first to get ID
        transaction = transactionRepository.save(transaction);
        log.info("Transaction created with ID: {}", transaction.getId());

        // Get payment gateway
        PaymentGateway gateway = gatewayFactory.getGateway(country);

        // Initialize payment with gateway
        PaymentInitializationResult result = gateway.initializePayment(
                transaction, 
                priceResult.getAmount(), 
                priceResult.getCurrency()
        );

        if (result.isSuccess()) {
            // Update transaction with gateway details
            transaction.setRedirectUrl(result.getRedirectUrl());
            transaction.setGatewayTransactionId(result.getGatewayTransactionId());
            transactionRepository.save(transaction);

            log.info("Payment initialized successfully. Redirect URL: {}", result.getRedirectUrl());

            return PaymentInitiationResponse.builder()
                    .transactionId(transaction.getId())
                    .redirectUrl(result.getRedirectUrl())
                    .amount(priceResult.getAmount())
                    .currency(priceResult.getCurrency())
                    .gateway(country.getGateway().name())
                    .status(TransactionStatus.PENDING.name())
                    .build();
        } else {
            // Update transaction to failed
            transaction.setStatus(TransactionStatus.FAILED);
            transactionRepository.save(transaction);

            log.error("Payment initialization failed: {}", result.getErrorMessage());
            throw new PaymentGatewayException("Payment initialization failed: " + result.getErrorMessage());
        }
    }

    @Transactional
    public void handleCallback(String gatewayTransactionId, TransactionStatus status, String additionalInfo) {
        log.info("Handling callback - Gateway Transaction ID: {}, Status: {}", gatewayTransactionId, status);

        Transaction transaction = transactionRepository.findByGatewayTransactionId(gatewayTransactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with gateway ID: " + gatewayTransactionId));

        // Idempotency check - don't update if already in final state
        if (transaction.getStatus() == TransactionStatus.SUCCESS || transaction.getStatus() == TransactionStatus.FAILED) {
            log.warn("Transaction {} already in final state: {}. Ignoring callback.", transaction.getId(), transaction.getStatus());
            return;
        }

        // Update transaction status
        TransactionStatus oldStatus = transaction.getStatus();
        transaction.setStatus(status);
        transactionRepository.save(transaction);

        log.info("Transaction {} status updated from {} to {}", transaction.getId(), oldStatus, status);
    }

    @Transactional(readOnly = true)
    public TransactionStatusResponse getTransactionStatus(Long transactionId) {
        log.info("Fetching transaction status for ID: {}", transactionId);

        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with ID: " + transactionId));

        return buildTransactionStatusResponse(transaction);
    }

    @Transactional(readOnly = true)
    public List<TransactionStatusResponse> getUserTransactions(Long userId) {
        log.info("Fetching transactions for user ID: {}", userId);

        List<Transaction> transactions = transactionRepository.findByUserId(userId);
        
        return transactions.stream()
                .map(this::buildTransactionStatusResponse)
                .collect(Collectors.toList());
    }

    private TransactionStatusResponse buildTransactionStatusResponse(Transaction transaction) {
        return TransactionStatusResponse.builder()
                .id(transaction.getId())
                .userId(transaction.getUser().getId())
                .userName(transaction.getUser().getName())
                .productId(transaction.getProduct().getId())
                .productName(transaction.getProduct().getName())
                .amount(transaction.getAmount())
                .currency(transaction.getCurrency())
                .status(transaction.getStatus().name())
                .gateway(transaction.getGateway().name())
                .gatewayTransactionId(transaction.getGatewayTransactionId())
                .createdAt(transaction.getCreatedAt())
                .updatedAt(transaction.getUpdatedAt())
                .build();
    }
}

