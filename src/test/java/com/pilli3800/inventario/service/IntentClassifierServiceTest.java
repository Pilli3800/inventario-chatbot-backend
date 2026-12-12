package com.pilli3800.inventario.service;

import com.pilli3800.inventario.data.dto.request.ia.ChatScreenContextRequest;
import com.pilli3800.inventario.data.dto.response.ia.IntentClassificationResult;
import com.pilli3800.inventario.data.models.chat.ChatMessage;
import com.pilli3800.inventario.data.models.enums.ChatIntent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.tool.ToolCallback;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IntentClassifierServiceTest {

    @Mock
    private ChatClient classifierChatClient;
    @Mock
    private ChatClient.ChatClientRequestSpec requestSpec;
    @Mock
    private ChatClient.CallResponseSpec callResponseSpec;

    @Test
    void debeClasificarYRetornarResultado() {
        IntentClassificationResult expected = new IntentClassificationResult(
                ChatIntent.CONSULTAR_STOCK,
                0.9d,
                "ok",
                "ITM001",
                "Item Uno",
                "SE",
                "SERV01"
        );

        prepararCadena(expected);
        IntentClassifierService service = new IntentClassifierService(classifierChatClient);

        IntentClassificationResult result = service.classify(
                "stock",
                new ChatScreenContextRequest("/inventario", "Inventario", "logistica", List.of("tabla"), List.of("ver")),
                List.of(chatMessage("USER", "hola"))
        );

        assertEquals(ChatIntent.CONSULTAR_STOCK, result.intent());
        assertEquals("ITM001", result.extractedItemCode());
    }

    @Test
    void debeRetornarFallbackCuandoLlegaNulo() {
        prepararCadena(null);
        IntentClassifierService service = new IntentClassifierService(classifierChatClient);

        IntentClassificationResult result = service.classify("hola", null, List.of());

        assertEquals(ChatIntent.FUERA_DE_CONTEXTO, result.intent());
        assertEquals(0.0d, result.confidence());
    }

    @Test
    void debeRetornarFallbackCuandoLanzaExcepcion() {
        when(classifierChatClient.prompt()).thenThrow(new RuntimeException("boom"));
        IntentClassifierService service = new IntentClassifierService(classifierChatClient);

        IntentClassificationResult result = service.classify("hola", null, List.of());

        assertEquals(ChatIntent.FUERA_DE_CONTEXTO, result.intent());
    }

    private void prepararCadena(IntentClassificationResult expected) {
        when(classifierChatClient.prompt()).thenReturn(requestSpec);
        when(requestSpec.system(anyString())).thenReturn(requestSpec);
        when(requestSpec.user(anyString())).thenReturn(requestSpec);
        when(requestSpec.call()).thenReturn(callResponseSpec);
        when(callResponseSpec.entity(IntentClassificationResult.class)).thenReturn(expected);
    }

    private ChatMessage chatMessage(String role, String content) {
        ChatMessage message = new ChatMessage();
        message.setRole(com.pilli3800.inventario.data.models.enums.ChatMessageRole.valueOf(role));
        message.setContent(content);
        return message;
    }
}
