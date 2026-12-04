package com.nexusbank.account.controller;

import com.nexusbank.account.dto.AccountDtos.LoanApplyRequest;
import com.nexusbank.account.entity.LoanEntity;
import com.nexusbank.account.service.LoanService;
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
@RequestMapping("/api/loans")
@RequiredArgsConstructor
public class LoanController {

    private final LoanService loanService;

    @PostMapping("/apply")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<LoanEntity> applyLoan(
            @Valid @RequestBody LoanApplyRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        Long customerId = ((Number) jwt.getClaim("customerId")).longValue();
        return ResponseEntity.status(HttpStatus.CREATED).body(loanService.applyLoan(customerId, request));
    }

    @GetMapping("/my-loans")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<LoanEntity>> myLoans(@AuthenticationPrincipal Jwt jwt) {
        Long customerId = ((Number) jwt.getClaim("customerId")).longValue();
        return ResponseEntity.ok(loanService.getCustomerLoans(customerId));
    }

    @GetMapping("/all")
    @PreAuthorize("hasAnyRole('MANAGER', 'EMPLOYEE')")
    public ResponseEntity<List<LoanEntity>> allLoans() {
        return ResponseEntity.ok(loanService.getAllLoans());
    }

    @PutMapping("/{loanId}/status")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<LoanEntity> updateLoanStatus(
            @PathVariable Long loanId,
            @RequestParam String status) {
        return ResponseEntity.ok(loanService.updateLoanStatus(loanId, status.toUpperCase()));
    }
}
