package com.pilli3800.inventario.data.dto.request.ia;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ChatRequestTest {

    @Test
    void debeGuardarCamposDelRequest() {
        ChatScreenContextRequest contexto = new ChatScreenContextRequest(
                "/chat",
                "Chat",
                "IA",
                List.of("a"),
                List.of("b")
        );

        ChatRequest request = new ChatRequest("hola", "s1", contexto);

        assertEquals("hola", request.message());
        assertEquals("s1", request.sessionId());
        assertEquals(contexto, request.contextoPantalla());
    }
}
