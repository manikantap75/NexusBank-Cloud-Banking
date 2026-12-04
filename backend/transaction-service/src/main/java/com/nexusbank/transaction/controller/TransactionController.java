package com.nexusbank.transaction.controller;

import com.nexusbank.transaction.dto.TransactionDtos.*;
import com.nexusbank.transaction.entity.TransactionEntity;
import com.nexusbank.transaction.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping("/transfer")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'EMPLOYEE', 'MANAGER')")
    public ResponseEntity<TransactionEntity> transfer(
            @Valid @RequestBody TransferRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.status(HttpStatus.CREATED).body(transactionService.executeTransfer(request, jwt));
    }

    @PostMapping("/deposit")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'EMPLOYEE', 'MANAGER')")
    public ResponseEntity<TransactionEntity> deposit(
            @Valid @RequestBody CashRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.status(HttpStatus.CREATED).body(transactionService.executeDeposit(request, jwt));
    }

    @PostMapping("/withdraw")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'EMPLOYEE', 'MANAGER')")
    public ResponseEntity<TransactionEntity> withdraw(
            @Valid @RequestBody CashRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.status(HttpStatus.CREATED).body(transactionService.executeWithdrawal(request, jwt));
    }

    @GetMapping("/my-passbook")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<TransactionEntity>> myPassbook(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(transactionService.getMyPassbook(jwt));
    }

    @GetMapping("/account/{accountNumber}")
    @PreAuthorize("hasAnyRole('MANAGER', 'EMPLOYEE')")
    public ResponseEntity<List<TransactionEntity>> accountLedger(@PathVariable String accountNumber) {
        return ResponseEntity.ok(transactionService.getAccountLedger(accountNumber));
    }

    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('MANAGER', 'EMPLOYEE')")
    public ResponseEntity<List<TransactionEntity>> allTransactions() {
        return ResponseEntity.ok(transactionService.getAllMasterTransactions());
    }
}
