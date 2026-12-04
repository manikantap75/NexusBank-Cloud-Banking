package com.nexusbank.transaction.repository;

import com.nexusbank.transaction.entity.TransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TransactionRepository extends JpaRepository<TransactionEntity, Long> {

    @Query("SELECT t FROM TransactionEntity t WHERE t.fromAccountNumber IN :accNos OR t.toAccountNumber IN :accNos ORDER BY t.createdAt DESC")
    List<TransactionEntity> findPassbookByAccounts(@Param("accNos") List<String> accNos);

    List<TransactionEntity> findAllByOrderByCreatedAtDesc();
}
