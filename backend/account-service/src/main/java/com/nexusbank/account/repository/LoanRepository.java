package com.nexusbank.account.repository;

import com.nexusbank.account.entity.LoanEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LoanRepository extends JpaRepository<LoanEntity, Long> {
    List<LoanEntity> findByCustomerIdOrderByAppliedAtDesc(Long customerId);
    List<LoanEntity> findAllByOrderByAppliedAtDesc();
}
