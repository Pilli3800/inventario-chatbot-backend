package com.pilli3800.inventario.service;

import com.pilli3800.inventario.data.dto.request.ia.ChatScreenContextRequest;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ChatPromptServiceTest {

    private final ChatPromptService chatPromptService = new ChatPromptService();

    @Test
    void debeConstruirPromptSinContexto() {
        String prompt = chatPromptService.construirPromptSistema(
                null,
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
        );

        assertTrue(prompt.contains("Roles del usuario autenticado: ADMIN"));
        assertTrue(prompt.contains("No uses tablas"));
    }

    @Test
    void debeConstruirPromptConContexto() {
        String prompt = chatPromptService.construirPromptSistema(
                new ChatScreenContextRequest(
                        "/inventario",
                        "Inventario",
                        "logistica",
                        List.of("tabla"),
                        List.of("ver")
                ),
                List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
        );

        assertTrue(prompt.contains("Contexto de pantalla actual"));
        assertTrue(prompt.contains("Ruta: /inventario"));
    }
}
