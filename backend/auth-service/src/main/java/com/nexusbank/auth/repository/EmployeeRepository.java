package com.nexusbank.auth.repository;

import com.nexusbank.auth.entity.EmployeeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<EmployeeEntity, Long> {
    Optional<EmployeeEntity> findByUserId(Long userId);
    boolean existsByPhone(String phone);
}
