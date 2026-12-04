package com.nexusbank.transaction.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexusbank.transaction.dto.TransactionDtos.*;
import com.nexusbank.transaction.entity.TransactionEntity;
import com.nexusbank.transaction.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final RestClient.Builder restClientBuilder;
    private final ObjectMapper objectMapper;

    @Value("${nexus.services.account-url:http://account-service:8082}")
    private String accountServiceUrl;

    @Transactional
    public TransactionEntity executeTransfer(TransferRequest req, Jwt jwt) {
        String sourceAcc = req.getFromAccountNumber().trim().toUpperCase();
        String targetAcc = req.getToAccountNumber().trim().toUpperCase();
        if (sourceAcc.equals(targetAcc)) {
            throw new IllegalArgumentException("Source and beneficiary accounts cannot be the same");
        }

        String role = jwt.getClaimAsString("role");
        if ("ROLE_CUSTOMER".equals(role)) {
            verifyCustomerOwnsAccount(sourceAcc, jwt.getTokenValue());
        }

        BalanceSettlementResponse settled = callSettleApi(
                new BalanceSettlementRequest("TRANSFER", sourceAcc, targetAcc, req.getAmount()),
                jwt.getTokenValue()
        );

        String ref = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return transactionRepository.save(TransactionEntity.builder()
                .referenceId(ref)
                .fromAccountNumber(sourceAcc)
                .toAccountNumber(targetAcc)
                .txnType("TRANSFER")
                .transferMode(req.getTransferMode() != null ? req.getTransferMode() : "IMPS")
                .amount(req.getAmount())
                .balanceAfter(settled.getSourceBalanceAfter())
                .remarks(req.getRemarks() != null && !req.getRemarks().isBlank()
                        ? req.getRemarks().trim() : "Fund transfer via " + req.getTransferMode())
                .initiatedByEmail(jwt.getSubject())
                .build());
    }

    @Transactional
    public TransactionEntity executeDeposit(CashRequest req, Jwt jwt) {
        String accNo = req.getAccountNumber().trim().toUpperCase();
        BalanceSettlementResponse settled = callSettleApi(
                new BalanceSettlementRequest("DEPOSIT", null, accNo, req.getAmount()),
                jwt.getTokenValue()
        );

        String ref = "DEP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return transactionRepository.save(TransactionEntity.builder()
                .referenceId(ref)
                .toAccountNumber(accNo)
                .txnType("DEPOSIT")
                .transferMode("CASH")
                .amount(req.getAmount())
                .balanceAfter(settled.getTargetBalanceAfter())
                .remarks(req.getRemarks() != null && !req.getRemarks().isBlank()
                        ? req.getRemarks().trim() : "Cash / Account Deposit")
                .initiatedByEmail(jwt.getSubject())
                .build());
    }

    @Transactional
    public TransactionEntity executeWithdrawal(CashRequest req, Jwt jwt) {
        String accNo = req.getAccountNumber().trim().toUpperCase();
        String role = jwt.getClaimAsString("role");
        if ("ROLE_CUSTOMER".equals(role)) {
            verifyCustomerOwnsAccount(accNo, jwt.getTokenValue());
        }

        BalanceSettlementResponse settled = callSettleApi(
                new BalanceSettlementRequest("WITHDRAWAL", accNo, null, req.getAmount()),
                jwt.getTokenValue()
        );

        String ref = "WDR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return transactionRepository.save(TransactionEntity.builder()
                .referenceId(ref)
                .fromAccountNumber(accNo)
                .txnType("WITHDRAWAL")
                .transferMode("CASH")
                .amount(req.getAmount())
                .balanceAfter(settled.getSourceBalanceAfter())
                .remarks(req.getRemarks() != null && !req.getRemarks().isBlank()
                        ? req.getRemarks().trim() : "Cash Withdrawal")
                .initiatedByEmail(jwt.getSubject())
                .build());
    }

    public List<TransactionEntity> getMyPassbook(Jwt jwt) {
        List<AccountInfoDto> accounts = fetchCustomerAccounts(jwt.getTokenValue());
        if (accounts.isEmpty()) {
            return List.of();
        }
        List<String> accNos = accounts.stream().map(AccountInfoDto::getAccountNumber).toList();
        return transactionRepository.findPassbookByAccounts(accNos);
    }

    public List<TransactionEntity> getAccountLedger(String accountNumber) {
        return transactionRepository.findPassbookByAccounts(List.of(accountNumber.trim().toUpperCase()));
    }

    public List<TransactionEntity> getAllMasterTransactions() {
        return transactionRepository.findAllByOrderByCreatedAtDesc();
    }

    private void verifyCustomerOwnsAccount(String accountNumber, String token) {
        List<AccountInfoDto> myAccounts = fetchCustomerAccounts(token);
        boolean owns = myAccounts.stream()
                .anyMatch(a -> a.getAccountNumber().equalsIgnoreCase(accountNumber));
        if (!owns) {
            throw new IllegalStateException("Access denied: you do not own account " + accountNumber);
        }
    }

    private List<AccountInfoDto> fetchCustomerAccounts(String token) {
        try {
            List<AccountInfoDto> list = restClientBuilder.build()
                    .get()
                    .uri(accountServiceUrl + "/api/accounts/me")
                    .header("Authorization", "Bearer " + token)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
            return list != null ? list : List.of();
        } catch (HttpClientErrorException ex) {
            throw new IllegalArgumentException(extractErrorMessage(ex));
        }
    }

    private BalanceSettlementResponse callSettleApi(BalanceSettlementRequest body, String token) {
        try {
            BalanceSettlementResponse res = restClientBuilder.build()
                    .post()
                    .uri(accountServiceUrl + "/api/accounts/internal/settle")
                    .header("Authorization", "Bearer " + token)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(BalanceSettlementResponse.class);
            if (res == null || !res.isSettled()) {
                throw new IllegalStateException("Account settlement did not complete");
            }
            return res;
        } catch (HttpClientErrorException ex) {
            throw new IllegalArgumentException(extractErrorMessage(ex));
        }
    }

    private String extractErrorMessage(HttpClientErrorException ex) {
        try {
            JsonNode node = objectMapper.readTree(ex.getResponseBodyAsString());
            if (node.has("message")) {
                return node.get("message").asText();
            }
        } catch (Exception ignored) {
        }
        return "Account service rejected operation: " + ex.getStatusCode();
    }
}
