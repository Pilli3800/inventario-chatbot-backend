package com.pilli3800.inventario.validator;

import com.pilli3800.inventario.exception.ValidationException;
import com.pilli3800.inventario.repository.ServicioRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ServicioUpdateValidatorTest {

    private final ServicioRepository servicioRepository = mock(ServicioRepository.class);
    private final ServicioUpdateValidator validator = new ServicioUpdateValidator(servicioRepository);

    @Test
    void aceptaServicioExistente() {
        when(servicioRepository.existsByCodigo("SERV01")).thenReturn(true);

        assertDoesNotThrow(() -> validator.validate("SERV01"));
    }

    @Test
    void rechazaServicioInexistente() {
        when(servicioRepository.existsByCodigo("SERV01")).thenReturn(false);

        ValidationException exception = assertThrows(ValidationException.class,
                () -> validator.validate("SERV01"));

        assertEquals(List.of("El servicio no existe"), exception.getErrors());
    }
}
