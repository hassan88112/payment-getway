package com.payment.gateway.service;

import com.payment.gateway.dto.CountryRequest;
import com.payment.gateway.exception.ResourceNotFoundException;
import com.payment.gateway.model.Country;
import com.payment.gateway.model.enums.PaymentGatewayType;
import com.payment.gateway.repository.CountryRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
public class CountryService {

    private final CountryRepository countryRepository;

    public CountryService(CountryRepository countryRepository) {
        this.countryRepository = countryRepository;
    }

    @Transactional
    public Country createCountry(CountryRequest request) {
        log.info("Creating country: {} ({})", request.getName(), request.getIsoCode());

        Country country = new Country();
        country.setName(request.getName());
        country.setIsoCode(request.getIsoCode().toUpperCase());
        country.setGateway(PaymentGatewayType.valueOf(request.getGateway().toUpperCase()));

        country = countryRepository.save(country);
        log.info("Country created with ID: {}", country.getId());

        return country;
    }

    @Transactional(readOnly = true)
    public Country getCountryById(Long id) {
        log.info("Fetching country with ID: {}", id);
        return countryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Country not found with ID: " + id));
    }

    @Transactional(readOnly = true)
    public Country getCountryByIsoCode(String isoCode) {
        log.info("Fetching country with ISO code: {}", isoCode);
        return countryRepository.findByIsoCode(isoCode.toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException("Country not found with ISO code: " + isoCode));
    }

    @Transactional(readOnly = true)
    public List<Country> getAllCountries() {
        log.info("Fetching all countries");
        return countryRepository.findAll();
    }

    @Transactional
    public Country updateCountry(Long id, CountryRequest request) {
        log.info("Updating country with ID: {}", id);

        Country country = countryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Country not found with ID: " + id));

        country.setName(request.getName());
        country.setIsoCode(request.getIsoCode().toUpperCase());
        country.setGateway(PaymentGatewayType.valueOf(request.getGateway().toUpperCase()));

        country = countryRepository.save(country);
        log.info("Country updated with ID: {}", country.getId());

        return country;
    }
}

