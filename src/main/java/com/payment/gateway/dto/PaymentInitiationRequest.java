package com.payment.gateway.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentInitiationRequest {

    @NotNull(message = "User ID is required")
    private Long userId;

    @NotNull(message = "Product ID is required")
    private Long productId;

    @NotBlank(message = "Country ISO code is required")
    @Size(min = 2, max = 2, message = "Country ISO code must be exactly 2 characters")
    @Pattern(regexp = "^[A-Z]{2}$", message = "Country ISO code must be 2 uppercase letters (e.g., EG, US)")
    private String countryIsoCode;
}

