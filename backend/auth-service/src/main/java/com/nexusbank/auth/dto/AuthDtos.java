package com.nexusbank.auth.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

public class AuthDtos {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LoginRequest {
        @NotBlank(message = "Email is required")
        @Email(message = "Please enter a valid email address")
        private String email;

        @NotBlank(message = "Password is required")
        @Size(min = 6, message = "Password must be at least 6 characters")
        private String password;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AuthResponse {
        private Long userId;
        private String username;
        private String fullName;
        private String email;
        private String role;
        private String token;
        private Long customerId;
        private Long employeeId;
        private String accountNumber;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CustomerRegisterRequest {
        @NotBlank(message = "Full legal name is required")
        @Size(min = 3, max = 100, message = "Name must be 3 to 100 characters")
        private String fullName;

        @NotBlank(message = "Email is required")
        @Email(message = "Valid email format is required")
        private String email;

        @NotBlank(message = "Phone number is required")
        @Pattern(regexp = "^[6-9][0-9]{9}$", message = "Phone must be a valid 10-digit Indian mobile number")
        private String phone;

        @NotBlank(message = "PAN number is required")
        @Pattern(regexp = "^[A-Z]{5}[0-9]{4}[A-Z]{1}$", message = "PAN must match format ABCDE1234F")
        private String pan;

        @NotNull(message = "Opening deposit is required")
        @DecimalMin(value = "500.00", message = "Minimum opening deposit is Rs. 500.00")
        @DecimalMax(value = "10000000.00", message = "Opening deposit exceeds single-entry limit")
        private BigDecimal initialDeposit;

        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 64, message = "Password must be 8 to 64 characters")
        private String password;

        @NotBlank(message = "City is required")
        private String city;

        @NotBlank(message = "Address is required")
        private String address;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class EmployeeRegisterRequest {
        @NotBlank(message = "Full name is required")
        @Size(min = 3, max = 100)
        private String fullName;

        @NotBlank(message = "Email is required")
        @Email(message = "Valid email format is required")
        private String email;

        @NotBlank(message = "Phone number is required")
        @Pattern(regexp = "^[6-9][0-9]{9}$", message = "Phone must be a valid 10-digit Indian mobile number")
        private String phone;

        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 64)
        private String password;

        @NotBlank(message = "Department is required")
        private String department;

        @NotBlank(message = "Designation is required")
        private String designation;

        @NotNull
        @DecimalMin(value = "15000.00", message = "Salary must be at least Rs. 15,000")
        private BigDecimal salary;

        @NotBlank(message = "Branch code is required")
        private String branchCode;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OpenAccountInternalRequest {
        private Long customerId;
        private String accountType;
        private BigDecimal initialDeposit;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AccountSummaryDto {
        private Long id;
        private String accountNumber;
        private BigDecimal balance;
        private String status;
    }
}
