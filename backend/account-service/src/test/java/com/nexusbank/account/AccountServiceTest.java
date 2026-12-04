package com.nexusbank.account;

import com.nexusbank.account.dto.AccountDtos.*;
import com.nexusbank.account.entity.AccountEntity;
import com.nexusbank.account.service.AccountService;
import com.nexusbank.account.service.LoanService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AccountServiceTest {

    @Autowired
    private AccountService accountService;

    @Autowired
    private LoanService loanService;

    @Test
    void transferSettlementDebitsAndCreditsAtomically() {
        AccountEntity acc1 = accountService.openAccount(new OpenAccountRequest(101L, "SAVINGS", new BigDecimal("5000.00")));
        AccountEntity acc2 = accountService.openAccount(new OpenAccountRequest(102L, "SAVINGS", new BigDecimal("1000.00")));

        BalanceSettlementResponse res = accountService.settleBalance(
                new BalanceSettlementRequest("TRANSFER", acc1.getAccountNumber(), acc2.getAccountNumber(), new BigDecimal("1500.00")));

        assertTrue(res.isSettled());
        assertEquals(0, new BigDecimal("3500.00").compareTo(res.getSourceBalanceAfter()));
        assertEquals(0, new BigDecimal("2500.00").compareTo(res.getTargetBalanceAfter()));
    }

    @Test
    void insufficientBalanceThrowsException() {
        AccountEntity acc1 = accountService.openAccount(new OpenAccountRequest(103L, "SAVINGS", new BigDecimal("200.00")));
        AccountEntity acc2 = accountService.openAccount(new OpenAccountRequest(104L, "SAVINGS", new BigDecimal("500.00")));

        assertThrows(IllegalArgumentException.class, () -> accountService.settleBalance(
                new BalanceSettlementRequest("TRANSFER", acc1.getAccountNumber(), acc2.getAccountNumber(), new BigDecimal("999.00"))));
    }

    @Test
    void loanEmiCalculationIsAccurate() {
        BigDecimal emi = loanService.computeMonthlyEmi(new BigDecimal("1000000"), new BigDecimal("8.5"), 120);
        assertEquals(0, new BigDecimal("12398.57").compareTo(emi));
    }
}
