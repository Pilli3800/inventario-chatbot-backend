package com.pilli3800.inventario.service;

import com.pilli3800.inventario.data.models.chat.ChatSession;
import com.pilli3800.inventario.exception.ValidationException;
import com.pilli3800.inventario.repository.ChatSessionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChatSessionServiceTest {

    @Mock
    private ChatSessionRepository chatSessionRepository;

    @InjectMocks
    private ChatSessionService chatSessionService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(chatSessionService, "sessionRetentionDays", 7);
    }

    @Test
    void debeCrearSesionSiNoSeEnvioSessionId() {
        when(chatSessionRepository.save(any(ChatSession.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ChatSession session = chatSessionService.getOrCreateSession(null, "user");

        assertEquals("user", session.getUsuario());
        assertNotNull(session.getSessionId());
    }

    @Test
    void debeRetornarSesionYActualizarFecha() {
        ChatSession session = session();
        when(chatSessionRepository.findBySessionId("s1")).thenReturn(Optional.of(session));
        when(chatSessionRepository.save(any(ChatSession.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ChatSession resultado = chatSessionService.getOrCreateSession("s1", "user");

        assertEquals("s1", resultado.getSessionId());
        assertNotNull(resultado.getFcActualizacion());
    }

    @Test
    void debeFallarSiSesionNoPerteneceAlUsuario() {
        ChatSession session = session();
        session.setUsuario("other");
        when(chatSessionRepository.findBySessionId("s1")).thenReturn(Optional.of(session));

        ValidationException exception = assertThrows(ValidationException.class,
                () -> chatSessionService.getSession("s1", "user"));

        assertTrue(exception.getErrors().get(0).contains("no pertenece"));
    }

    @Test
    void debeEliminarSesion() {
        ChatSession session = session();
        when(chatSessionRepository.findBySessionId("s1")).thenReturn(Optional.of(session));

        chatSessionService.deleteSession("s1", "user");

        org.mockito.Mockito.verify(chatSessionRepository).delete(session);
    }

    @Test
    void debeEliminarSesionesExpiradas() {
        ChatSession session = session();
        when(chatSessionRepository.findSessionsToDelete(any(LocalDateTime.class))).thenReturn(List.of(session));

        chatSessionService.deleteExpiredSessions();

        org.mockito.Mockito.verify(chatSessionRepository).deleteAll(List.of(session));
    }

    private ChatSession session() {
        ChatSession session = new ChatSession();
        session.setSessionId("s1");
        session.setUsuario("user");
        return session;
    }
}
