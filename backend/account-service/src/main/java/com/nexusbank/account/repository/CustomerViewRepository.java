package com.nexusbank.account.repository;

import com.nexusbank.account.entity.CustomerViewEntity;
import com.nexusbank.account.entity.EmployeeViewEntity;
import com.nexusbank.account.entity.UserViewEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CustomerViewRepository extends JpaRepository<CustomerViewEntity, Long> {}
