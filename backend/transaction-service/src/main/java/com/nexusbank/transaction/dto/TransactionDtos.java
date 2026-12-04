package com.nexusbank.transaction.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

public class TransactionDtos {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TransferRequest {
        @NotBlank(message = "Source account number is required")
        @Pattern(regexp = "^NXB[0-9]{8}$", message = "Invalid source account format (expected NXBxxxxxxxx)")
        private String fromAccountNumber;

        @NotBlank(message = "Beneficiary account number is required")
        @Pattern(regexp = "^NXB[0-9]{8}$", message = "Invalid beneficiary account format (expected NXBxxxxxxxx)")
        private String toAccountNumber;

        @NotNull(message = "Transfer amount is required")
        @DecimalMin(value = "1.00", message = "Minimum transfer amount is Rs. 1.00")
        @DecimalMax(value = "1000000.00", message = "Single transfer cannot exceed Rs. 10,00,000")
        private BigDecimal amount;

        @Pattern(regexp = "^(IMPS|NEFT|RTGS)$", message = "Transfer mode must be IMPS, NEFT, or RTGS")
        private String transferMode = "IMPS";

        @Size(max = 200, message = "Remarks must not exceed 200 characters")
        private String remarks;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CashRequest {
        @NotBlank(message = "Account number is required")
        @Pattern(regexp = "^NXB[0-9]{8}$", message = "Invalid account number format (expected NXBxxxxxxxx)")
        private String accountNumber;

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "1.00", message = "Minimum amount is Rs. 1.00")
        @DecimalMax(value = "500000.00", message = "Single cash desk operation limit is Rs. 5,00,000")
        private BigDecimal amount;

        @Size(max = 200)
        private String remarks;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BalanceSettlementRequest {
        private String operation;
        private String fromAccountNumber;
        private String toAccountNumber;
        private BigDecimal amount;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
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
    public static class AccountInfoDto {
        private Long id;
        private Long customerId;
        private String accountNumber;
        private BigDecimal balance;
        private String status;
    }
}
