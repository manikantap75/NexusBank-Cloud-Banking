package com.nexusbank.transaction;

import com.nexusbank.transaction.dto.TransactionDtos.TransferRequest;
import com.nexusbank.transaction.service.TransactionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.oauth2.jwt.Jwt;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
class TransactionServiceTest {

    @Autowired
    private TransactionService transactionService;

    @Test
    void sameAccountTransferIsRejectedByBusinessValidation() {
        Jwt fakeJwt = new Jwt("tok", Instant.now(), Instant.now().plusSeconds(60),
                Map.of("alg", "HS256"), Map.of("sub", "user@nexusbank.com", "role", "ROLE_CUSTOMER"));
        TransferRequest req = new TransferRequest("NXB10010001", "NXB10010001", new BigDecimal("500.00"), "IMPS", "Self");
        assertThrows(IllegalArgumentException.class, () -> transactionService.executeTransfer(req, fakeJwt));
    }
}
