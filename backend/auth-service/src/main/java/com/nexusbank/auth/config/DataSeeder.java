package com.nexusbank.auth.config;

import com.nexusbank.auth.entity.CustomerEntity;
import com.nexusbank.auth.entity.EmployeeEntity;
import com.nexusbank.auth.entity.UserEntity;
import com.nexusbank.auth.repository.CustomerRepository;
import com.nexusbank.auth.repository.EmployeeRepository;
import com.nexusbank.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class DataSeeder implements ApplicationRunner {

    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (userRepository.count() > 0) {
            return;
        }

        String defaultHash = passwordEncoder.encode("Password@123");

        UserEntity manager = userRepository.save(UserEntity.builder()
                .username("rajesh_manager")
                .email("rajesh.sharma@nexusbank.com")
                .passwordHash(defaultHash)
                .fullName("Rajesh Sharma")
                .role("ROLE_MANAGER")
                .status("ACTIVE")
                .build());

        employeeRepository.save(EmployeeEntity.builder()
                .userId(manager.getId())
                .employeeCode("EMP-1001")
                .phone("9876543210")
                .department("Executive Management")
                .designation("Branch Manager")
                .salary(new BigDecimal("145000.00"))
                .branchCode("NXSB-BLR-01")
                .status("ACTIVE")
                .build());

        UserEntity teller = userRepository.save(UserEntity.builder()
                .username("priya_teller")
                .email("priya.verma@nexusbank.com")
                .passwordHash(defaultHash)
                .fullName("Priya Verma")
                .role("ROLE_EMPLOYEE")
                .status("ACTIVE")
                .build());

        employeeRepository.save(EmployeeEntity.builder()
                .userId(teller.getId())
                .employeeCode("EMP-1002")
                .phone("9876543211")
                .department("Retail Banking")
                .designation("Senior Teller")
                .salary(new BigDecimal("68000.00"))
                .branchCode("NXSB-BLR-01")
                .status("ACTIVE")
                .build());

        UserEntity cust1 = userRepository.save(UserEntity.builder()
                .username("manikanta_p")
                .email("manikanta.p@nexusbank.com")
                .passwordHash(defaultHash)
                .fullName("Manikanta Pagadala")
                .role("ROLE_CUSTOMER")
                .status("ACTIVE")
                .build());

        customerRepository.save(CustomerEntity.builder()
                .userId(cust1.getId())
                .phone("7093831595")
                .pan("ABCDE1234F")
                .city("Hyderabad")
                .address("Hitech City, Madhapur, Hyderabad")
                .kycStatus("VERIFIED")
                .build());

        UserEntity cust2 = userRepository.save(UserEntity.builder()
                .username("ananya_r")
                .email("ananya.reddy@nexusbank.com")
                .passwordHash(defaultHash)
                .fullName("Ananya Reddy")
                .role("ROLE_CUSTOMER")
                .status("ACTIVE")
                .build());

        customerRepository.save(CustomerEntity.builder()
                .userId(cust2.getId())
                .phone("9123456780")
                .pan("FGHIJ5678K")
                .city("Bengaluru")
                .address("Indiranagar 100ft Road, Bengaluru")
                .kycStatus("VERIFIED")
                .build());
    }
}
