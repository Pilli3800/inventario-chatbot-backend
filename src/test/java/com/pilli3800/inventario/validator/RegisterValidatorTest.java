package com.pilli3800.inventario.validator;

import com.pilli3800.inventario.data.dto.request.RegisterRequest;
import com.pilli3800.inventario.exception.ValidationException;
import com.pilli3800.inventario.repository.RoleRepository;
import com.pilli3800.inventario.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegisterValidatorTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @InjectMocks
    private RegisterValidator registerValidator;

    @Test
    void debeAceptarRegistroValido() {
        when(userRepository.existsByIdentUsuario("USER01")).thenReturn(false);
        when(userRepository.existsByDni("12345678")).thenReturn(false);
        when(userRepository.existsByEmail("user@test.com")).thenReturn(false);
        when(roleRepository.existsByNombreRol("ADMIN")).thenReturn(true);

        registerValidator.validate(request());
    }

    @Test
    void debeRechazarRegistroConErrores() {
        when(userRepository.existsByIdentUsuario("USER01")).thenReturn(true);
        when(userRepository.existsByDni("12345678")).thenReturn(true);
        when(userRepository.existsByEmail("user@test.com")).thenReturn(true);
        when(roleRepository.existsByNombreRol("ADMIN")).thenReturn(false);
        RegisterRequest request = request();

        ValidationException exception = assertThrows(ValidationException.class, () -> registerValidator.validate(request));

        assertEquals(
                java.util.List.of(
                        "IdentUsuario ya existe",
                        "DNI ya existe",
                        "Email ya existe",
                        "Rol no existe: ADMIN"
                ),
                exception.getErrors()
        );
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
}
