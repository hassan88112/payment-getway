package com.payment.gateway.service;

import com.payment.gateway.dto.UserRequest;
import com.payment.gateway.exception.ResourceNotFoundException;
import com.payment.gateway.model.Country;
import com.payment.gateway.model.User;
import com.payment.gateway.repository.CountryRepository;
import com.payment.gateway.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final CountryRepository countryRepository;

    public UserService(UserRepository userRepository, CountryRepository countryRepository) {
        this.userRepository = userRepository;
        this.countryRepository = countryRepository;
    }

    @Transactional
    public User createUser(UserRequest request) {
        log.info("Creating user with email: {}", request.getEmail());

        Country country = countryRepository.findById(request.getCountryId())
                .orElseThrow(() -> new ResourceNotFoundException("Country not found with ID: " + request.getCountryId()));

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setCountry(country);

        user = userRepository.save(user);
        log.info("User created with ID: {}", user.getId());

        return user;
    }

    @Transactional(readOnly = true)
    public User getUserById(Long id) {
        log.info("Fetching user with ID: {}", id);
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));
    }

    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        log.info("Fetching all users");
        return userRepository.findAll();
    }

    @Transactional
    public User updateUser(Long id, UserRequest request) {
        log.info("Updating user with ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));

        Country country = countryRepository.findById(request.getCountryId())
                .orElseThrow(() -> new ResourceNotFoundException("Country not found with ID: " + request.getCountryId()));

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setCountry(country);

        user = userRepository.save(user);
        log.info("User updated with ID: {}", user.getId());

        return user;
    }
}

