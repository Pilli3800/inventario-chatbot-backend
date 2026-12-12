package com.pilli3800.inventario.service;

import com.pilli3800.inventario.data.dto.auth.AuthResponse;
import com.pilli3800.inventario.data.dto.request.LoginRequest;
import com.pilli3800.inventario.data.dto.request.RegisterRequest;
import com.pilli3800.inventario.data.models.user.Role;
import com.pilli3800.inventario.data.models.user.User;
import com.pilli3800.inventario.repository.RoleRepository;
import com.pilli3800.inventario.repository.UserRepository;
import com.pilli3800.inventario.security.jwt.JwtService;
import com.pilli3800.inventario.validator.RegisterValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private RegisterValidator registerValidator;

    @InjectMocks
    private AuthService authService;

    @Test
    void debeHacerLogin() {
        User user = user();
        when(authenticationManager.authenticate(any())).thenReturn(null);
        when(userRepository.findByIdentUsuario("USER01")).thenReturn(Optional.of(user));
        when(jwtService.generateToken(any(UserDetails.class), eq("USER01"))).thenReturn("token");

        AuthResponse response = authService.login(new LoginRequest("USER01", "pass"));

        assertEquals("Bearer token", response.token());
    }

    @Test
    void debeRegistrar() {
        RegisterRequest request = request();
        Role role = role("ADMIN");
        when(passwordEncoder.encode("Pass1234!")).thenReturn("encoded");
        when(roleRepository.findByNombreRol("ADMIN")).thenReturn(Optional.of(role));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwtService.generateToken(any(UserDetails.class), eq("USER01"))).thenReturn("token");

        AuthResponse response = authService.register(request);

        assertEquals("Bearer token", response.token());
        verify(registerValidator).validate(request);
    }

    @Test
    void debeCambiarPassword() {
        User user = user();
        when(userRepository.findByIdentUsuario("USER01")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("old", "encoded-old")).thenReturn(true);
        when(passwordEncoder.encode("Newpass1!")).thenReturn("encoded-new");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        authService.cambiarPassword("USER01", "old", "Newpass1!");

        assertEquals("encoded-new", user.getPassword());
    }

    @Test
    void debeFallarSiPasswordActualNoCoincide() {
        User user = user();
        when(userRepository.findByIdentUsuario("USER01")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("mal", "encoded-old")).thenReturn(false);

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> authService.cambiarPassword("USER01", "mal", "Newpass1!"));

        assertEquals("Contraseña actual incorrecta", exception.getMessage());
    }

    private RegisterRequest request() {
        return new RegisterRequest(
                "USER01",
                "12345678",
                "user@test.com",
                "Pass1234!",
                "Juan",
                "Perez",
                Set.of("ADMIN")
        );
    }

    private User user() {
        User user = new User();
        user.setId(1L);
        user.setIdentUsuario("USER01");
        user.setDni("12345678");
        user.setEmail("user@test.com");
        user.setNombres("Juan");
        user.setApellidos("Perez");
        user.setPassword("encoded-old");
        user.setEnabled(true);
        user.setRoles(Set.of(role("ADMIN")));
        return user;
    }

    private Role role(String nombre) {
        Role role = new Role();
        role.setId(1L);
        role.setNombreRol(nombre);
        return role;
    }
}
