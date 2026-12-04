package com.nexusbank.account.service;

import com.nexusbank.account.dto.AccountDtos.*;
import com.nexusbank.account.entity.CustomerViewEntity;
import com.nexusbank.account.entity.EmployeeViewEntity;
import com.nexusbank.account.entity.UserViewEntity;
import com.nexusbank.account.repository.AccountRepository;
import com.nexusbank.account.repository.CustomerViewRepository;
import com.nexusbank.account.repository.EmployeeViewRepository;
import com.nexusbank.account.repository.UserViewRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ManagementService {

    private final EmployeeViewRepository employeeRepository;
    private final CustomerViewRepository customerRepository;
    private final UserViewRepository userRepository;
    private final AccountRepository accountRepository;

    public List<EmployeeDetailDto> getAllEmployees() {
        Map<Long, UserViewEntity> userMap = userRepository.findAll().stream()
                .collect(Collectors.toMap(UserViewEntity::getId, u -> u));

        return employeeRepository.findAll().stream().map(emp -> {
            UserViewEntity u = userMap.get(emp.getUserId());
            return EmployeeDetailDto.builder()
                    .id(emp.getId())
                    .userId(emp.getUserId())
                    .employeeCode(emp.getEmployeeCode())
                    .fullName(u != null ? u.getFullName() : "Staff")
                    .email(u != null ? u.getEmail() : "")
                    .phone(emp.getPhone())
                    .department(emp.getDepartment())
                    .designation(emp.getDesignation())
                    .salary(emp.getSalary())
                    .branchCode(emp.getBranchCode())
                    .status(emp.getStatus())
                    .build();
        }).toList();
    }

    @Transactional
    public EmployeeViewEntity updateEmployee(Long employeeId, UpdateEmployeeRequest req) {
        EmployeeViewEntity emp = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found: " + employeeId));
        emp.setDepartment(req.getDepartment().trim());
        emp.setDesignation(req.getDesignation().trim());
        emp.setSalary(req.getSalary());
        if (req.getStatus() != null) {
            emp.setStatus(req.getStatus());
        }
        return employeeRepository.save(emp);
    }

    public List<CustomerDetailDto> getAllCustomers() {
        Map<Long, UserViewEntity> userMap = userRepository.findAll().stream()
                .collect(Collectors.toMap(UserViewEntity::getId, u -> u));

        return customerRepository.findAll().stream().map(c -> {
            UserViewEntity u = userMap.get(c.getUserId());
            return CustomerDetailDto.builder()
                    .id(c.getId())
                    .userId(c.getUserId())
                    .fullName(u != null ? u.getFullName() : "Customer")
                    .email(u != null ? u.getEmail() : "")
                    .phone(c.getPhone())
                    .pan(c.getPan())
                    .city(c.getCity())
                    .address(c.getAddress())
                    .kycStatus(c.getKycStatus())
                    .accounts(accountRepository.findByCustomerId(c.getId()))
                    .build();
        }).toList();
    }

    public CustomerDetailDto getCustomer360(Long customerId) {
        CustomerViewEntity c = customerRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found: " + customerId));
        UserViewEntity u = userRepository.findById(c.getUserId()).orElse(null);

        return CustomerDetailDto.builder()
                .id(c.getId())
                .userId(c.getUserId())
                .fullName(u != null ? u.getFullName() : "Customer")
                .email(u != null ? u.getEmail() : "")
                .phone(c.getPhone())
                .pan(c.getPan())
                .city(c.getCity())
                .address(c.getAddress())
                .kycStatus(c.getKycStatus())
                .accounts(accountRepository.findByCustomerId(c.getId()))
                .build();
    }

    @Transactional
    public CustomerViewEntity updateCustomer(Long customerId, UpdateCustomerRequest req) {
        CustomerViewEntity c = customerRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found: " + customerId));
        c.setCity(req.getCity().trim());
        c.setAddress(req.getAddress().trim());
        if (req.getKycStatus() != null) {
            c.setKycStatus(req.getKycStatus());
        }
        return customerRepository.save(c);
    }
}
