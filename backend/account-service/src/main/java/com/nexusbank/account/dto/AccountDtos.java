package com.nexusbank.account.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.util.List;

public class AccountDtos {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OpenAccountRequest {
        @NotNull(message = "Customer ID is required")
        private Long customerId;

        @Pattern(regexp = "^(SAVINGS|CURRENT|FD)$", message = "Account type must be SAVINGS, CURRENT, or FD")
        private String accountType = "SAVINGS";

        @NotNull
        @DecimalMin(value = "0.00", message = "Initial deposit cannot be negative")
        private BigDecimal initialDeposit;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BalanceSettlementRequest {
        @NotBlank(message = "Operation is required (DEPOSIT, WITHDRAWAL, TRANSFER)")
        private String operation;

        private String fromAccountNumber;
        private String toAccountNumber;

        @NotNull
        @DecimalMin(value = "1.00", message = "Amount must be at least Rs. 1.00")
        private BigDecimal amount;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class BalanceSettlementResponse {
        private boolean settled;
        private BigDecimal sourceBalanceAfter;
        private BigDecimal targetBalanceAfter;
        private Long sourceCustomerId;
        private Long targetCustomerId;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateCardSettingsRequest {
        @DecimalMin(value = "1000.00", message = "Minimum daily card limit is Rs. 1,000")
        @DecimalMax(value = "500000.00", message = "Maximum daily card limit is Rs. 5,00,000")
        private BigDecimal dailyLimit;

        private Boolean cardFrozen;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateEmployeeRequest {
        @NotBlank(message = "Department is required")
        private String department;

        @NotBlank(message = "Designation is required")
        private String designation;

        @NotNull(message = "Salary is required")
        @DecimalMin(value = "15000.00", message = "Salary must be at least Rs. 15,000")
        private BigDecimal salary;

        @Pattern(regexp = "^(ACTIVE|ON_LEAVE|SUSPENDED)$", message = "Invalid employee status")
        private String status;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateCustomerRequest {
        @NotBlank(message = "City is required")
        private String city;

        @NotBlank(message = "Address is required")
        private String address;

        @Pattern(regexp = "^(VERIFIED|PENDING|REJECTED)$", message = "Invalid KYC status")
        private String kycStatus;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LoanApplyRequest {
        @Pattern(regexp = "^(HOME|PERSONAL|EDUCATION|VEHICLE)$", message = "Loan type must be HOME, PERSONAL, EDUCATION, or VEHICLE")
        private String loanType;

        @NotNull(message = "Principal amount is required")
        @DecimalMin(value = "10000.00", message = "Minimum loan amount is Rs. 10,000")
        @DecimalMax(value = "10000000.00", message = "Maximum loan amount is Rs. 1,00,00,000")
        private BigDecimal principalAmount;

        @NotNull(message = "Interest rate is required")
        @DecimalMin(value = "4.00", message = "Interest rate must be >= 4%")
        @DecimalMax(value = "24.00", message = "Interest rate must be <= 24%")
        private BigDecimal interestRate;

        @NotNull(message = "Tenure in months is required")
        @Min(value = 6, message = "Minimum loan tenure is 6 months")
        @Max(value = 360, message = "Maximum loan tenure is 360 months")
        private Integer tenureMonths;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class EmployeeDetailDto {
        private Long id;
        private Long userId;
        private String employeeCode;
        private String fullName;
        private String email;
        private String phone;
        private String department;
        private String designation;
        private BigDecimal salary;
        private String branchCode;
        private String status;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CustomerDetailDto {
        private Long id;
        private Long userId;
        private String fullName;
        private String email;
        private String phone;
        private String pan;
        private String city;
        private String address;
        private String kycStatus;
        private List<com.nexusbank.account.entity.AccountEntity> accounts;
    }
}
