package com.pilli3800.inventario.exception;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ValidationExceptionTest {

    @Test
    void conservaLosErrores() {
        ValidationException exception = new ValidationException(List.of("error 1", "error 2"));

        assertEquals("Validation failed", exception.getMessage());
        assertEquals(List.of("error 1", "error 2"), exception.getErrors());
    }
}
