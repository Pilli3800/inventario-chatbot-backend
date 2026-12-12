package com.pilli3800.inventario.security.user;

import com.pilli3800.inventario.data.models.user.Role;
import com.pilli3800.inventario.data.models.user.User;
import com.pilli3800.inventario.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService service;

    @Test
    void debeCargarUsuarioConAuthorities() {
        when(userRepository.findByIdentUsuario("USER01")).thenReturn(Optional.of(user()));

        UserDetails userDetails = service.loadUserByUsername("USER01");

        assertEquals("USER01", userDetails.getUsername());
        assertTrue(userDetails.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
    }

    @Test
    void debeLanzarSiNoExisteUsuario() {
        when(userRepository.findByIdentUsuario("USER01")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> service.loadUserByUsername("USER01"));
    }

    private User user() {
        User user = new User();
        user.setIdentUsuario("USER01");
        user.setPassword("encoded");
        user.setEnabled(true);

        Role role = new Role();
        role.setNombreRol("ADMIN");
        user.setRoles(Set.of(role));
        return user;
    }
}
