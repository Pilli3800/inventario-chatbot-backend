package com.pilli3800.inventario.service;

import com.pilli3800.inventario.data.dto.request.ia.ChatScreenContextRequest;
import com.pilli3800.inventario.data.dto.response.ia.ChatResponse;
import com.pilli3800.inventario.data.models.chat.ChatMessage;
import com.pilli3800.inventario.data.models.chat.ChatSession;
import com.pilli3800.inventario.data.models.enums.ChatMessageRole;
import com.pilli3800.inventario.data.models.enums.ChatIntent;
import com.pilli3800.inventario.tool.chat.CapacidadesTools;
import com.pilli3800.inventario.tool.chat.SoporteUsuarioTools;
import com.pilli3800.inventario.tool.consumo.ConsumoTools;
import com.pilli3800.inventario.tool.inventario.InventarioStockTools;
import com.pilli3800.inventario.tool.item.ItemTools;
import com.pilli3800.inventario.tool.movimiento.MovimientoTools;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChatOrchestratorTest {

    @Mock
    private ChatClient chatClient;
    @Mock
    private ChatClient.ChatClientRequestSpec chatRequestSpec;
    @Mock
    private ChatClient.CallResponseSpec callResponseSpec;
    @Mock
    private ItemTools itemTools;
    @Mock
    private MovimientoTools movimientoTools;
    @Mock
    private ConsumoTools consumoTools;
    @Mock
    private CapacidadesTools capacidadesTools;
    @Mock
    private SoporteUsuarioTools soporteUsuarioTools;
    @Mock
    private InventarioStockTools inventarioStockTools;
    @Mock
    private ChatSessionService chatSessionService;
    @Mock
    private ChatMemoryService chatMemoryService;
    @Mock
    private IaChatMetricaService iaChatMetricaService;
    @Mock
    private DomainGuardService domainGuardService;
    @Mock
    private ChatPromptService chatPromptService;

    @InjectMocks
    private ChatOrchestrator chatOrchestrator;

    @Test
    void debeResponderFlujoNormal() {
        prepararCadenaChat("respuesta");
        ChatSession session = session("session-real");
        List<ChatMessage> mensajes = List.of(message(ChatMessageRole.USER, "hola"));
        Collection<? extends GrantedAuthority> roles = List.of(new SimpleGrantedAuthority("ROLE_ADMIN"));

        when(chatSessionService.getOrCreateSession("session-1", "user")).thenReturn(session);
        when(chatMemoryService.getRecentMessages(session)).thenReturn(mensajes);
        when(domainGuardService.evaluarConIntencion(anyString(), any(), anyList()))
                .thenReturn(new DomainGuardService.DomainGuardDecision(null, ChatIntent.CAPACIDADES_CHAT));
        when(chatPromptService.construirPromptSistema(any(), any())).thenReturn("prompt");

        ChatResponse response = chatOrchestrator.chat(
                "hola",
                "session-1",
                "user",
                roles,
                contexto()
        );

        assertEquals("session-real", response.sessionId());
        assertEquals("respuesta", response.message());
        verify(chatMemoryService).saveInteraction(session, "hola", "respuesta");
        verify(iaChatMetricaService).registrarConsulta(anyString(), eq("user"), eq("hola"), eq("respuesta"), eq(true), isNull(), any());
    }

    @Test
    void debeBloquearCuandoDomainGuardLoIndica() {
        ChatSession session = session("session-real");
        List<ChatMessage> mensajes = List.of(message(ChatMessageRole.USER, "hola"));

        when(chatSessionService.getOrCreateSession("session-1", "user")).thenReturn(session);
        when(chatMemoryService.getRecentMessages(session)).thenReturn(mensajes);
        when(domainGuardService.evaluarConIntencion(anyString(), any(), anyList()))
                .thenReturn(new DomainGuardService.DomainGuardDecision("bloqueado", null));

        ChatResponse response = chatOrchestrator.chat(
                "hola",
                "session-1",
                "user",
                List.of(),
                contexto()
        );

        assertEquals("session-real", response.sessionId());
        assertEquals("bloqueado", response.message());
        verifyNoInteractions(chatClient);
        verify(chatMemoryService).saveInteraction(session, "hola", "bloqueado");
    }

    @Test
    void debeRegistrarErrorCuandoLaChatLanzaExcepcion() {
        prepararCadenaChatExcepcion(new RuntimeException("boom"));
        ChatSession session = session("session-real");

        when(chatSessionService.getOrCreateSession("session-1", "user")).thenReturn(session);
        when(chatMemoryService.getRecentMessages(session)).thenReturn(List.of());
        when(domainGuardService.evaluarConIntencion(anyString(), any(), anyList()))
                .thenReturn(new DomainGuardService.DomainGuardDecision(null, ChatIntent.CAPACIDADES_CHAT));
        when(chatPromptService.construirPromptSistema(any(), any())).thenReturn("prompt");

        assertThrows(RuntimeException.class, () -> chatOrchestrator.chat(
                "hola",
                "session-1",
                "user",
                List.of(),
                contexto()
        ));

        verify(iaChatMetricaService).registrarConsulta(anyString(), eq("user"), eq("hola"), isNull(), eq(false), eq("boom"), any());
        verify(chatMemoryService, never()).saveInteraction(any(), any(), any());
    }

    @Test
    void debeIgnorarErrorDeMetrica() {
        prepararCadenaChat("respuesta");
        ChatSession session = session("session-real");
        when(chatSessionService.getOrCreateSession("session-1", "user")).thenReturn(session);
        when(chatMemoryService.getRecentMessages(session)).thenReturn(List.of());
        when(domainGuardService.evaluarConIntencion(anyString(), any(), anyList()))
                .thenReturn(new DomainGuardService.DomainGuardDecision(null, ChatIntent.CAPACIDADES_CHAT));
        when(chatPromptService.construirPromptSistema(any(), any())).thenReturn("prompt");
        doThrow(new RuntimeException("fallo-metrica"))
                .when(iaChatMetricaService)
                .registrarConsulta(anyString(), anyString(), anyString(), any(), anyBoolean(), any(), any());

        ChatResponse response = chatOrchestrator.chat(
                "hola",
                "session-1",
                "user",
                List.of(),
                contexto()
        );

        assertEquals("respuesta", response.message());
        verify(chatMemoryService).saveInteraction(session, "hola", "respuesta");
    }

    private void prepararCadenaChat(String respuesta) {
        when(chatClient.prompt()).thenReturn(chatRequestSpec);
        when(chatRequestSpec.system(anyString())).thenReturn(chatRequestSpec);
        when(chatRequestSpec.messages(org.mockito.ArgumentMatchers.<List<Message>>any())).thenReturn(chatRequestSpec);
        when(chatRequestSpec.toolCallbacks(any(ToolCallback[].class))).thenReturn(chatRequestSpec);
        when(chatRequestSpec.call()).thenReturn(callResponseSpec);
        when(callResponseSpec.content()).thenReturn(respuesta);
    }

    private void prepararCadenaChatExcepcion(RuntimeException exception) {
        when(chatClient.prompt()).thenReturn(chatRequestSpec);
        when(chatRequestSpec.system(anyString())).thenReturn(chatRequestSpec);
        when(chatRequestSpec.messages(org.mockito.ArgumentMatchers.<List<Message>>any())).thenReturn(chatRequestSpec);
        when(chatRequestSpec.toolCallbacks(any(ToolCallback[].class))).thenReturn(chatRequestSpec);
        when(chatRequestSpec.call()).thenReturn(callResponseSpec);
        when(callResponseSpec.content()).thenThrow(exception);
    }

    private ChatScreenContextRequest contexto() {
        return new ChatScreenContextRequest(
                "/inventario",
                "Inventario",
                "inventario",
                List.of("tabla"),
                List.of("ver")
        );
    }

    private ChatSession session(String sessionId) {
        ChatSession session = new ChatSession();
        session.setSessionId(sessionId);
        session.setUsuario("user");
        return session;
    }

    private ChatMessage message(ChatMessageRole role, String content) {
        ChatMessage message = new ChatMessage();
        message.setRole(role);
        message.setContent(content);
        return message;
    }
}
