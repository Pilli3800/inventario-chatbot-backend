package com.pilli3800.inventario.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UserServiceTest {

    private final UserService userService = new UserService(null);

    @AfterEach
    void limpiarContexto() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void debeRetornarIdentUsuario() {
        var auth = new UsernamePasswordAuthenticationToken(
                "USER01",
                "clave",
                List.of(new SimpleGrantedAuthority("ROLE_ADMINISTRACION"))
        );
        SecurityContextHolder.getContext().setAuthentication(auth);

        assertEquals("USER01", userService.getIdentUsuario());
    }

    @Test
    void debeRetornarNullSiUsuarioAnonimo() {
        var auth = new UsernamePasswordAuthenticationToken("anonymousUser", "clave", List.of());
        SecurityContextHolder.getContext().setAuthentication(auth);

        assertNull(userService.getIdentUsuario());
    }

    @Test
    void debeRetornarRolesYValidarAdmin() {
        var auth = new UsernamePasswordAuthenticationToken(
                "USER01",
                "clave",
                List.of(
                        new SimpleGrantedAuthority("ROLE_ADMINISTRACION"),
                        new SimpleGrantedAuthority("ROLE_GERENCIA")
                )
        );
        SecurityContextHolder.getContext().setAuthentication(auth);

        assertEquals(2, userService.getUserRoles().size());
        assertTrue(userService.isAdmin());
    }
}
