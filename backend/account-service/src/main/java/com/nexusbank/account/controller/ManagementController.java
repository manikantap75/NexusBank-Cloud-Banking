package com.nexusbank.account.controller;

import com.nexusbank.account.dto.AccountDtos.*;
import com.nexusbank.account.entity.CustomerViewEntity;
import com.nexusbank.account.entity.EmployeeViewEntity;
import com.nexusbank.account.service.ManagementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/management")
@RequiredArgsConstructor
public class ManagementController {

    private final ManagementService managementService;

    @GetMapping("/employees")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<List<EmployeeDetailDto>> getAllEmployees() {
        return ResponseEntity.ok(managementService.getAllEmployees());
    }

    @PutMapping("/employees/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<EmployeeViewEntity> updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody UpdateEmployeeRequest request) {
        return ResponseEntity.ok(managementService.updateEmployee(id, request));
    }

    @GetMapping("/customers")
    @PreAuthorize("hasAnyRole('MANAGER', 'EMPLOYEE')")
    public ResponseEntity<List<CustomerDetailDto>> getAllCustomers() {
        return ResponseEntity.ok(managementService.getAllCustomers());
    }

    @GetMapping("/customers/{customerId}/360")
    @PreAuthorize("hasAnyRole('MANAGER', 'EMPLOYEE')")
    public ResponseEntity<CustomerDetailDto> getCustomer360(@PathVariable Long customerId) {
        return ResponseEntity.ok(managementService.getCustomer360(customerId));
    }

    @PutMapping("/customers/{customerId}")
    @PreAuthorize("hasAnyRole('MANAGER', 'EMPLOYEE')")
    public ResponseEntity<CustomerViewEntity> updateCustomer(
            @PathVariable Long customerId,
            @Valid @RequestBody UpdateCustomerRequest request) {
        return ResponseEntity.ok(managementService.updateCustomer(customerId, request));
    }
}
