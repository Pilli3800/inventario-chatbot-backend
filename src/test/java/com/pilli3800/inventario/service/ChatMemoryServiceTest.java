package com.pilli3800.inventario.service;

import com.pilli3800.inventario.data.dto.response.ia.ChatHistoryResponse;
import com.pilli3800.inventario.data.models.chat.ChatMessage;
import com.pilli3800.inventario.data.models.chat.ChatSession;
import com.pilli3800.inventario.data.models.enums.ChatMessageRole;
import com.pilli3800.inventario.repository.ChatMessageRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChatMemoryServiceTest {

    @Mock
    private ChatMessageRepository chatMessageRepository;

    @InjectMocks
    private ChatMemoryService chatMemoryService;

    @Test
    void debeInvertirMensajesRecientes() {
        ChatSession session = session();
        ChatMessage uno = message(session, 1L, ChatMessageRole.USER, "1");
        ChatMessage dos = message(session, 2L, ChatMessageRole.ASSISTANT, "2");
        when(chatMessageRepository.findTop20BySessionOrderByIdDesc(session)).thenReturn(new ArrayList<>(List.of(uno, dos)));

        List<ChatMessage> mensajes = chatMemoryService.getRecentMessages(session);

        assertEquals(List.of(dos, uno), mensajes);
    }

    @Test
    void debeConstruirHistorial() {
        ChatSession session = session();
        ChatMessage mensaje = message(session, 1L, ChatMessageRole.USER, "hola");
        when(chatMessageRepository.findBySessionOrderByIdAsc(session)).thenReturn(List.of(mensaje));

        ChatHistoryResponse response = chatMemoryService.getHistory(session);

        assertEquals("session-1", response.sessionId());
        assertEquals(1, response.messages().size());
        assertEquals("user", response.messages().get(0).role());
        assertEquals("hola", response.messages().get(0).message());
    }

    @Test
    void debeGuardarInteraccionUsuarioYAsistente() {
        ChatSession session = session();

        chatMemoryService.saveInteraction(session, "hola", "respuesta");

        ArgumentCaptor<ChatMessage> captor = ArgumentCaptor.forClass(ChatMessage.class);
        verify(chatMessageRepository, org.mockito.Mockito.times(2)).save(captor.capture());

        List<ChatMessage> valores = captor.getAllValues();
        assertEquals(ChatMessageRole.USER, valores.get(0).getRole());
        assertEquals("hola", valores.get(0).getContent());
        assertEquals(ChatMessageRole.ASSISTANT, valores.get(1).getRole());
        assertEquals("respuesta", valores.get(1).getContent());
    }

    private ChatSession session() {
        ChatSession session = new ChatSession();
        session.setSessionId("session-1");
        session.setUsuario("usuario");
        return session;
    }

    private ChatMessage message(ChatSession session, Long id, ChatMessageRole role, String content) {
        ChatMessage message = new ChatMessage();
        message.setSession(session);
        message.setId(id);
        message.setRole(role);
        message.setContent(content);
        return message;
    }
}
