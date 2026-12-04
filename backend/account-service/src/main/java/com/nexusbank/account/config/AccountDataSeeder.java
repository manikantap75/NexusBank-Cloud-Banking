package com.nexusbank.account.config;

import com.nexusbank.account.entity.AccountEntity;
import com.nexusbank.account.entity.CustomerViewEntity;
import com.nexusbank.account.entity.LoanEntity;
import com.nexusbank.account.repository.AccountRepository;
import com.nexusbank.account.repository.CustomerViewRepository;
import com.nexusbank.account.repository.LoanRepository;
import com.nexusbank.account.service.LoanService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class AccountDataSeeder implements ApplicationRunner {

    private final AccountRepository accountRepository;
    private final CustomerViewRepository customerRepository;
    private final LoanRepository loanRepository;
    private final LoanService loanService;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (accountRepository.count() > 0) {
            return;
        }
        List<CustomerViewEntity> customers = customerRepository.findAll();
        if (customers.isEmpty()) {
            return;
        }

        CustomerViewEntity first = customers.get(0);
        accountRepository.save(AccountEntity.builder()
                .customerId(first.getId())
                .accountNumber("NXB10010001")
                .accountType("SAVINGS")
                .ifscCode("NXSB0001001")
                .balance(new BigDecimal("185420.50"))
                .dailyLimit(new BigDecimal("100000.00"))
                .cardFrozen(false)
                .status("ACTIVE")
                .build());

        loanRepository.save(LoanEntity.builder()
                .customerId(first.getId())
                .loanType("HOME")
                .principalAmount(new BigDecimal("2500000.00"))
                .interestRate(new BigDecimal("8.50"))
                .tenureMonths(240)
                .monthlyEmi(loanService.computeMonthlyEmi(
                        new BigDecimal("2500000.00"), new BigDecimal("8.50"), 240))
                .status("PENDING")
                .build());

        if (customers.size() > 1) {
            CustomerViewEntity second = customers.get(1);
            accountRepository.save(AccountEntity.builder()
                    .customerId(second.getId())
                    .accountNumber("NXB10010002")
                    .accountType("SAVINGS")
                    .ifscCode("NXSB0001001")
                    .balance(new BigDecimal("92500.00"))
                    .dailyLimit(new BigDecimal("100000.00"))
                    .cardFrozen(false)
                    .status("ACTIVE")
                    .build());
        }
    }
}
