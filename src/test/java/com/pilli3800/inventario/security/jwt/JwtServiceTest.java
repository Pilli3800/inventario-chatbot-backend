package com.pilli3800.inventario.security.jwt;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private final JwtService jwtService = new JwtService(
            "01234567890123456789012345678901",
            60
    );

    @Test
    void debeGenerarYLeerToken() {
        User userDetails = new User(
                "USER01",
                "encoded",
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
        );

        String token = jwtService.generateToken(userDetails, "USER01");

        assertEquals("USER01", jwtService.extractUsername(token));
        assertEquals(List.of("ROLE_ADMIN"), jwtService.extractRoles(token));
        assertTrue(jwtService.isTokenValid(token, userDetails));
    }
}
