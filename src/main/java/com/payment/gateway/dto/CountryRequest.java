package com.payment.gateway.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CountryRequest {

    @NotBlank(message = "Country name is required")
    private String name;

    @NotBlank(message = "ISO code is required")
    @Pattern(regexp = "[A-Z]{2}", message = "ISO code must be 2 uppercase letters")
    private String isoCode;

    @NotNull(message = "Gateway is required")
    private String gateway;
}

