package com.nexusbank.auth.repository;

import com.nexusbank.auth.entity.CustomerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<CustomerEntity, Long> {
    Optional<CustomerEntity> findByUserId(Long userId);
    boolean existsByPhone(String phone);
    boolean existsByPanIgnoreCase(String pan);
}
