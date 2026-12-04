package com.nexusbank.account.service;

import com.nexusbank.account.dto.AccountDtos.*;
import com.nexusbank.account.entity.AccountEntity;
import com.nexusbank.account.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;

    public List<AccountEntity> getCustomerAccounts(Long customerId) {
        return accountRepository.findByCustomerId(customerId);
    }

    @Transactional
    public AccountEntity openAccount(OpenAccountRequest request) {
        String accNo = generateUniqueAccountNumber();
        return accountRepository.save(AccountEntity.builder()
                .customerId(request.getCustomerId())
                .accountNumber(accNo)
                .accountType(request.getAccountType() != null ? request.getAccountType() : "SAVINGS")
                .ifscCode("NXSB0001001")
                .balance(request.getInitialDeposit() != null ? request.getInitialDeposit() : BigDecimal.ZERO)
                .dailyLimit(new BigDecimal("100000.00"))
                .cardFrozen(false)
                .status("ACTIVE")
                .build());
    }

    @Transactional
    public AccountEntity updateAccountStatus(String accountNumber, String status, Long callerCustomerId, String callerRole) {
        if (!"ACTIVE".equals(status) && !"FROZEN".equals(status) && !"CLOSED".equals(status)) {
            throw new IllegalArgumentException("Status must be ACTIVE, FROZEN, or CLOSED");
        }
        AccountEntity account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + accountNumber));

        if ("ROLE_CUSTOMER".equals(callerRole) && !account.getCustomerId().equals(callerCustomerId)) {
            throw new IllegalStateException("Customers may only update their own account status");
        }

        account.setStatus(status);
        return accountRepository.save(account);
    }

    @Transactional
    public AccountEntity updateCardSettings(String accountNumber, UpdateCardSettingsRequest req, Long callerCustomerId) {
        AccountEntity account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + accountNumber));
        if (!account.getCustomerId().equals(callerCustomerId)) {
            throw new IllegalStateException("Unauthorized card update");
        }
        if (req.getDailyLimit() != null) {
            account.setDailyLimit(req.getDailyLimit());
        }
        if (req.getCardFrozen() != null) {
            account.setCardFrozen(req.getCardFrozen());
        }
        return accountRepository.save(account);
    }

    @Transactional
    public BalanceSettlementResponse settleBalance(BalanceSettlementRequest req) {
        String op = req.getOperation().toUpperCase();
        BigDecimal amount = req.getAmount();

        if ("DEPOSIT".equals(op)) {
            AccountEntity target = accountRepository.findByAccountNumberForUpdate(req.getToAccountNumber())
                    .orElseThrow(() -> new IllegalArgumentException("Target account not found: " + req.getToAccountNumber()));
            ensureActive(target, "Target");
            target.setBalance(target.getBalance().add(amount));
            accountRepository.save(target);
            return BalanceSettlementResponse.builder()
                    .settled(true)
                    .targetBalanceAfter(target.getBalance())
                    .targetCustomerId(target.getCustomerId())
                    .build();
        }

        if ("WITHDRAWAL".equals(op)) {
            AccountEntity source = accountRepository.findByAccountNumberForUpdate(req.getFromAccountNumber())
                    .orElseThrow(() -> new IllegalArgumentException("Source account not found: " + req.getFromAccountNumber()));
            ensureActive(source, "Source");
            if (source.getBalance().compareTo(amount) < 0) {
                throw new IllegalArgumentException("Insufficient balance in account " + source.getAccountNumber());
            }
            source.setBalance(source.getBalance().subtract(amount));
            accountRepository.save(source);
            return BalanceSettlementResponse.builder()
                    .settled(true)
                    .sourceBalanceAfter(source.getBalance())
                    .sourceCustomerId(source.getCustomerId())
                    .build();
        }

        if ("TRANSFER".equals(op)) {
            if (req.getFromAccountNumber() == null || req.getToAccountNumber() == null
                    || req.getFromAccountNumber().equals(req.getToAccountNumber())) {
                throw new IllegalArgumentException("Source and beneficiary accounts must be distinct");
            }
            // Deterministic lock ordering prevents deadlocks under concurrent transfers
            String first = req.getFromAccountNumber().compareTo(req.getToAccountNumber()) <= 0
                    ? req.getFromAccountNumber() : req.getToAccountNumber();
            String second = first.equals(req.getFromAccountNumber())
                    ? req.getToAccountNumber() : req.getFromAccountNumber();

            AccountEntity firstLock = accountRepository.findByAccountNumberForUpdate(first)
                    .orElseThrow(() -> new IllegalArgumentException("Account not found: " + first));
            AccountEntity secondLock = accountRepository.findByAccountNumberForUpdate(second)
                    .orElseThrow(() -> new IllegalArgumentException("Account not found: " + second));

            AccountEntity source = first.equals(req.getFromAccountNumber()) ? firstLock : secondLock;
            AccountEntity target = first.equals(req.getToAccountNumber()) ? firstLock : secondLock;

            ensureActive(source, "Source");
            ensureActive(target, "Beneficiary");

            if (source.getBalance().compareTo(amount) < 0) {
                throw new IllegalArgumentException("Insufficient balance for transfer. Available: Rs. " + source.getBalance());
            }
            if (Boolean.TRUE.equals(source.getCardFrozen())) {
                throw new IllegalArgumentException("Account card/debit is currently locked by holder");
            }

            source.setBalance(source.getBalance().subtract(amount));
            target.setBalance(target.getBalance().add(amount));
            accountRepository.save(source);
            accountRepository.save(target);

            return BalanceSettlementResponse.builder()
                    .settled(true)
                    .sourceBalanceAfter(source.getBalance())
                    .targetBalanceAfter(target.getBalance())
                    .sourceCustomerId(source.getCustomerId())
                    .targetCustomerId(target.getCustomerId())
                    .build();
        }

        throw new IllegalArgumentException("Unsupported operation: " + op);
    }

    private void ensureActive(AccountEntity account, String label) {
        if (!"ACTIVE".equalsIgnoreCase(account.getStatus())) {
            throw new IllegalArgumentException(label + " account " + account.getAccountNumber() + " is " + account.getStatus());
        }
    }

    private String generateUniqueAccountNumber() {
        for (int attempt = 0; attempt < 10; attempt++) {
            String candidate = "NXB" + ThreadLocalRandom.current().nextInt(10010000, 99999999);
            if (accountRepository.findByAccountNumber(candidate).isEmpty()) {
                return candidate;
            }
        }
        throw new IllegalStateException("Failed to generate unique account number");
    }
}
