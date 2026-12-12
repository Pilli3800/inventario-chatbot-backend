package com.pilli3800.inventario.data.dto.response.ia;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ChatResponseTest {

    @Test
    void debeGuardarCamposDeRespuesta() {
        ChatResponse response = new ChatResponse("s1", "respuesta");

        assertEquals("s1", response.sessionId());
        assertEquals("respuesta", response.message());
    }
}
