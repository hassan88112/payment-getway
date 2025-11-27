package com.payment.gateway.repository;

import com.payment.gateway.model.ProductPrice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductPriceRepository extends JpaRepository<ProductPrice, Long> {
    
    Optional<ProductPrice> findByProductIdAndCountryId(Long productId, Long countryId);
}

