package com.nexusbank.account.controller;

import com.nexusbank.account.dto.AccountDtos.*;
import com.nexusbank.account.entity.AccountEntity;
import com.nexusbank.account.service.AccountService;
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
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @GetMapping("/me")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<AccountEntity>> getMyAccounts(@AuthenticationPrincipal Jwt jwt) {
        Long customerId = extractCustomerId(jwt);
        return ResponseEntity.ok(accountService.getCustomerAccounts(customerId));
    }

    @PostMapping("/open")
    public ResponseEntity<AccountEntity> openAccount(@Valid @RequestBody OpenAccountRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(accountService.openAccount(request));
    }

    @PatchMapping("/{accountNumber}/status")
    @PreAuthorize("hasAnyRole('MANAGER', 'EMPLOYEE', 'CUSTOMER')")
    public ResponseEntity<AccountEntity> updateStatus(
            @PathVariable String accountNumber,
            @RequestParam String status,
            @AuthenticationPrincipal Jwt jwt) {
        Long customerId = jwt.hasClaim("customerId") ? extractCustomerId(jwt) : null;
        String role = jwt.getClaimAsString("role");
        return ResponseEntity.ok(accountService.updateAccountStatus(accountNumber, status.toUpperCase(), customerId, role));
    }

    @PatchMapping("/{accountNumber}/card")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<AccountEntity> updateCardSettings(
            @PathVariable String accountNumber,
            @Valid @RequestBody UpdateCardSettingsRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(accountService.updateCardSettings(accountNumber, request, extractCustomerId(jwt)));
    }

    @PostMapping("/internal/settle")
    public ResponseEntity<BalanceSettlementResponse> settleBalance(
            @Valid @RequestBody BalanceSettlementRequest request) {
        return ResponseEntity.ok(accountService.settleBalance(request));
    }

    private Long extractCustomerId(Jwt jwt) {
        Object claim = jwt.getClaim("customerId");
        if (claim instanceof Number num) {
            return num.longValue();
        }
        throw new IllegalStateException("Authenticated token does not belong to a customer");
    }
}
