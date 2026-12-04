package com.nexusbank.auth.controller;

import com.nexusbank.auth.dto.AuthDtos.*;
import com.nexusbank.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/register/customer")
    public ResponseEntity<AuthResponse> registerCustomer(@Valid @RequestBody CustomerRegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registerCustomer(request));
    }

    @PostMapping("/register/employee")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<AuthResponse> registerEmployee(@Valid @RequestBody EmployeeRegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registerEmployee(request));
    }

    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> currentClaims(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(Map.of(
                "email", jwt.getSubject(),
                "role", jwt.getClaimAsString("role"),
                "fullName", jwt.getClaimAsString("fullName"),
                "userId", jwt.getClaim("userId")
        ));
    }
}
