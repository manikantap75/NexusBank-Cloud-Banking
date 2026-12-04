package com.nexusbank.account.repository;

import com.nexusbank.account.entity.UserViewEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserViewRepository extends JpaRepository<UserViewEntity, Long> {
    Optional<UserViewEntity> findByEmailIgnoreCase(String email);
}
