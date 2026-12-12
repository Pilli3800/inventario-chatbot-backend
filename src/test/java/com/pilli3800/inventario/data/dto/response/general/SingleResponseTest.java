package com.pilli3800.inventario.data.dto.response.general;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SingleResponseTest {

    @Test
    void debeCrearRespuestaConTimestampAutomatico() {
        SingleResponse<String> response = new SingleResponse<>(200, "/test", "contenido");

        assertEquals(200, response.status());
        assertEquals("/test", response.path());
        assertEquals("contenido", response.content());
        assertNotNull(response.timestamp());
    }
}
