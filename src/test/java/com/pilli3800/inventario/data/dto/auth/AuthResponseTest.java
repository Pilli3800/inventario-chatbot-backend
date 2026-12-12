package com.pilli3800.inventario.data.dto.auth;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AuthResponseTest {

    @Test
    void debeRetornarToken() {
        AuthResponse response = new AuthResponse("Bearer token");

        assertEquals("Bearer token", response.token());
    }
}
