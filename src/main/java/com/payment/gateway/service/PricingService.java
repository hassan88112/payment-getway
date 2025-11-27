package com.payment.gateway.service;

import com.payment.gateway.model.Country;
import com.payment.gateway.model.Product;
import com.payment.gateway.model.ProductPrice;
import com.payment.gateway.repository.ProductPriceRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Service
@Slf4j
public class PricingService {

    private final ProductPriceRepository productPriceRepository;

    public PricingService(ProductPriceRepository productPriceRepository) {
        this.productPriceRepository = productPriceRepository;
    }

    @Transactional(readOnly = true)
    public PriceResult calculatePrice(Product product, Country country) {
        log.info("Calculating price for product ID: {} in country: {}", product.getId(), country.getIsoCode());

        // First, try to find localized price
        Optional<ProductPrice> productPrice = productPriceRepository.findByProductIdAndCountryId(
                product.getId(), 
                country.getId()
        );

        if (productPrice.isPresent()) {
            log.info("Using localized price: {} {}", productPrice.get().getPrice(), productPrice.get().getCurrency());
            return PriceResult.builder()
                    .amount(productPrice.get().getPrice())
                    .currency(productPrice.get().getCurrency())
                    .isLocalizedPrice(true)
                    .build();
        }

        // Fallback to base price
        log.info("Using base price: {} USD", product.getBasePrice());
        return PriceResult.builder()
                .amount(product.getBasePrice())
                .currency("USD")
                .isLocalizedPrice(false)
                .build();
    }

    public static class PriceResult {
        private BigDecimal amount;
        private String currency;
        private boolean isLocalizedPrice;

        public static PriceResultBuilder builder() {
            return new PriceResultBuilder();
        }

        public BigDecimal getAmount() {
            return amount;
        }

        public String getCurrency() {
            return currency;
        }

        public boolean isLocalizedPrice() {
            return isLocalizedPrice;
        }

        public static class PriceResultBuilder {
            private BigDecimal amount;
            private String currency;
            private boolean isLocalizedPrice;

            public PriceResultBuilder amount(BigDecimal amount) {
                this.amount = amount;
                return this;
            }

            public PriceResultBuilder currency(String currency) {
                this.currency = currency;
                return this;
            }

            public PriceResultBuilder isLocalizedPrice(boolean isLocalizedPrice) {
                this.isLocalizedPrice = isLocalizedPrice;
                return this;
            }

            public PriceResult build() {
                PriceResult result = new PriceResult();
                result.amount = this.amount;
                result.currency = this.currency;
                result.isLocalizedPrice = this.isLocalizedPrice;
                return result;
            }
        }
    }
}

