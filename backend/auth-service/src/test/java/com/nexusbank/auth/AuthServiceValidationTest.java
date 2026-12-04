package com.nexusbank.auth;

import com.nexusbank.auth.dto.AuthDtos.LoginRequest;
import com.nexusbank.auth.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AuthServiceValidationTest {

    @Autowired
    private AuthService authService;

    @Test
    void seededManagerCanAuthenticateAndReceiveJwt() {
        var res = authService.login(new LoginRequest("rajesh.sharma@nexusbank.com", "Password@123"));
        assertNotNull(res.getToken());
        assertEquals("ROLE_MANAGER", res.getRole());
    }

    @Test
    void invalidPasswordThrowsIllegalArgument() {
        assertThrows(IllegalArgumentException.class,
                () -> authService.login(new LoginRequest("rajesh.sharma@nexusbank.com", "WrongPass")));
    }
}
