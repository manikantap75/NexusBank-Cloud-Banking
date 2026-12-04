package com.nexusbank.auth.service;

import com.nexusbank.auth.dto.AuthDtos.*;
import com.nexusbank.auth.entity.CustomerEntity;
import com.nexusbank.auth.entity.EmployeeEntity;
import com.nexusbank.auth.entity.UserEntity;
import com.nexusbank.auth.repository.CustomerRepository;
import com.nexusbank.auth.repository.EmployeeRepository;
import com.nexusbank.auth.repository.UserRepository;
import com.nexusbank.auth.security.JwtTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;
    private final RestClient.Builder restClientBuilder;

    @Value("${nexus.services.account-url:http://account-service:8082}")
    private String accountServiceUrl;

    public AuthResponse login(LoginRequest request) {
        UserEntity user = userRepository.findByEmailIgnoreCase(request.getEmail().trim())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password");
        }
        if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) {
            throw new IllegalStateException("User account is suspended. Contact branch administrator.");
        }

        Long customerId = customerRepository.findByUserId(user.getId()).map(CustomerEntity::getId).orElse(null);
        Long employeeId = employeeRepository.findByUserId(user.getId()).map(EmployeeEntity::getId).orElse(null);
        String token = jwtTokenService.generateToken(user, customerId, employeeId);

        String accountNumber = null;
        if (customerId != null) {
            accountNumber = fetchPrimaryAccountNumber(token);
        }

        return AuthResponse.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole())
                .token(token)
                .customerId(customerId)
                .employeeId(employeeId)
                .accountNumber(accountNumber)
                .build();
    }

    @Transactional
    public AuthResponse registerCustomer(CustomerRegisterRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        String pan = request.getPan().trim().toUpperCase();

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("An account with this email already exists");
        }
        if (customerRepository.existsByPhone(request.getPhone())) {
            throw new IllegalArgumentException("Phone number is already registered");
        }
        if (customerRepository.existsByPanIgnoreCase(pan)) {
            throw new IllegalArgumentException("PAN number is already registered");
        }

        UserEntity user = userRepository.save(UserEntity.builder()
                .username(email.split("@")[0] + "_" + UUID.randomUUID().toString().substring(0, 4))
                .email(email)
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName().trim())
                .role("ROLE_CUSTOMER")
                .status("ACTIVE")
                .build());

        CustomerEntity customer = customerRepository.save(CustomerEntity.builder()
                .userId(user.getId())
                .phone(request.getPhone().trim())
                .pan(pan)
                .city(request.getCity().trim())
                .address(request.getAddress().trim())
                .kycStatus("VERIFIED")
                .build());

        String token = jwtTokenService.generateToken(user, customer.getId(), null);

        // Microservice call to account-service to provision the primary savings account
        AccountSummaryDto openedAccount = restClientBuilder.build()
                .post()
                .uri(accountServiceUrl + "/api/accounts/open")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .body(new OpenAccountInternalRequest(customer.getId(), "SAVINGS", request.getInitialDeposit()))
                .retrieve()
                .body(AccountSummaryDto.class);

        return AuthResponse.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole())
                .token(token)
                .customerId(customer.getId())
                .accountNumber(openedAccount != null ? openedAccount.getAccountNumber() : null)
                .build();
    }

    @Transactional
    public AuthResponse registerEmployee(EmployeeRegisterRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("An account with this email already exists");
        }
        if (employeeRepository.existsByPhone(request.getPhone())) {
            throw new IllegalArgumentException("Phone number is already registered");
        }

        UserEntity user = userRepository.save(UserEntity.builder()
                .username(email.split("@")[0] + "_" + UUID.randomUUID().toString().substring(0, 4))
                .email(email)
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName().trim())
                .role("ROLE_EMPLOYEE")
                .status("ACTIVE")
                .build());

        EmployeeEntity employee = employeeRepository.save(EmployeeEntity.builder()
                .userId(user.getId())
                .employeeCode("EMP-" + (1000 + user.getId()))
                .phone(request.getPhone().trim())
                .department(request.getDepartment().trim())
                .designation(request.getDesignation().trim())
                .salary(request.getSalary())
                .branchCode(request.getBranchCode().trim().toUpperCase())
                .status("ACTIVE")
                .build());

        String token = jwtTokenService.generateToken(user, null, employee.getId());
        return AuthResponse.builder()
                .userId(user.getId())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole())
                .token(token)
                .employeeId(employee.getId())
                .build();
    }

    private String fetchPrimaryAccountNumber(String token) {
        try {
            List<AccountSummaryDto> accounts = restClientBuilder.build()
                    .get()
                    .uri(accountServiceUrl + "/api/accounts/me")
                    .header("Authorization", "Bearer " + token)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
            return (accounts != null && !accounts.isEmpty()) ? accounts.get(0).getAccountNumber() : null;
        } catch (Exception ex) {
            return null;
        }
    }
}
