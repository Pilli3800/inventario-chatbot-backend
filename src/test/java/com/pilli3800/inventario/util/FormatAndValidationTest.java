package com.pilli3800.inventario.util;

import com.pilli3800.inventario.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.Month;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FormatAndValidationTest {

    @Test
    void debeFormatearFechaHora() {
        LocalDateTime fecha = LocalDateTime.of(2026, Month.JUNE, 12, 14, 35);

        assertEquals("12/06/2026 14:35", DateFormat.formatearFechaHora(fecha));
    }

    @Test
    void debeRetornarCadenaVaciaCuandoLaFechaEsNula() {
        assertEquals("", DateFormat.formatearFechaHora(null));
    }

    @Test
    void debeReemplazarNuloPorVacio() {
        assertAll(
                () -> assertEquals("", TextFormat.reemplazarNuloPorVacio(null)),
                () -> assertEquals("texto", TextFormat.reemplazarNuloPorVacio("texto"))
        );
    }

    @Test
    void debeNormalizarTextoYObtenerPrimeraPalabra() {
        assertEquals("hola mundo", TextNormalizer.normalize("  Hola, Mundo!"));
        assertEquals("hola", TextNormalizer.firstWord("  Hola, Mundo!"));
    }

    @Test
    void debeNormalizarCodigo() {
        assertAll(
                () -> assertEquals("ABC123", TextNormalizer.normalizeCode(" a b c 123")),
                () -> assertEquals("", TextNormalizer.normalizeCode(null))
        );
    }

    @Test
    void debeValidarRucCorrectoEIncorrecto() {
        assertAll(
                () -> assertFalse(RucValidator.isValid(null)),
                () -> assertFalse(RucValidator.isValid("123")),
                () -> assertTrue(RucValidator.isValid("20123456743")),
                () -> assertFalse(RucValidator.isValid("20123456744"))
        );
    }

    @Test
    void debeConservarErroresEnValidationException() {
        ValidationException exception = new ValidationException(List.of("campo requerido", "valor invalido"));

        assertEquals("Validation failed", exception.getMessage());
        assertEquals(List.of("campo requerido", "valor invalido"), exception.getErrors());
    }
}
