package com.pilli3800.inventario.tool.chat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class CapacidadesToolsTest {

    private final CapacidadesTools tools = new CapacidadesTools();

    @Test
    void describeCapacidades() {
        String texto = tools.getCapacidadesDelChat();

        assertTrue(texto.contains("Puedo ayudarte"));
        assertTrue(texto.contains("No puedo"));
    }
}
