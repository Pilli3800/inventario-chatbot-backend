package com.pilli3800.inventario.service;

import com.pilli3800.inventario.data.dto.request.ia.ChatScreenContextRequest;
import com.pilli3800.inventario.data.dto.response.ia.ChatResponse;
import com.pilli3800.inventario.data.models.chat.ChatMessage;
import com.pilli3800.inventario.data.models.chat.ChatSession;
import com.pilli3800.inventario.data.models.enums.ChatMessageRole;
import com.pilli3800.inventario.data.models.enums.ChatIntent;
import com.pilli3800.inventario.exception.ChatProcessingException;
import com.pilli3800.inventario.tool.chat.CapacidadesTools;
import com.pilli3800.inventario.tool.chat.SoporteUsuarioTools;
import com.pilli3800.inventario.tool.consumo.ConsumoTools;
import com.pilli3800.inventario.tool.inventario.InventarioStockTools;
import com.pilli3800.inventario.tool.item.ItemTools;
import com.pilli3800.inventario.tool.movimiento.MovimientoTools;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ChatOrchestrator {

    private final ChatClient chatClient;
    private final ItemTools itemTools;
    private final MovimientoTools movimientoTools;
    private final ConsumoTools consumoTools;
    private final CapacidadesTools capacidadesTools;
    private final SoporteUsuarioTools soporteUsuarioTools;
    private final InventarioStockTools inventarioStockTools;
    private final ChatSessionService chatSessionService;
    private final ChatMemoryService chatMemoryService;
    private final IaChatMetricaService iaChatMetricaService;
    private final DomainGuardService domainGuardService;
    private final ChatPromptService chatPromptService;
    private final ConcurrentHashMap<String, RateWindow> rateWindows = new ConcurrentHashMap<>();

    @Autowired(required = false)
    @Qualifier("geminiChatClient")
    private ChatClient geminiChatClient;

    @Value("${inventario.chat.max-requests-per-minute:20}")
    private int maxRequestsPerMinute = 20;

    public ChatResponse chat(
            String message,
            String sessionId,
            String usuario,
            Collection<? extends GrantedAuthority> roles,
            ChatScreenContextRequest contextoPantalla
    ) {
        long inicioMs = System.currentTimeMillis();
        String sessionIdMetrica = sessionId;

        try {
            validarFrecuencia(usuario);
            ChatSession session = chatSessionService.getOrCreateSession(sessionId, usuario);
            sessionIdMetrica = session.getSessionId();
            List<ChatMessage> recentMessages = chatMemoryService.getRecentMessages(session);

            DomainGuardService.DomainGuardDecision guardDecision = domainGuardService.evaluarConIntencion(
                    message,
                    contextoPantalla,
                    recentMessages
            );
            String respuestaBloqueada = guardDecision.blockedResponse();
            if (respuestaBloqueada != null) {
                chatMemoryService.saveInteraction(session, message, respuestaBloqueada);
                registrarMetrica(
                        sessionIdMetrica,
                        usuario,
                        message,
                        respuestaBloqueada,
                        true,
                        null,
                        calcularTiempoRespuestaMs(inicioMs)
                );

                return new ChatResponse(session.getSessionId(), respuestaBloqueada);
            }

            List<Message> messages = new ArrayList<>();
            for (ChatMessage chatMessage : recentMessages) {
                if (chatMessage.getRole() == ChatMessageRole.USER) {
                    messages.add(new UserMessage(chatMessage.getContent()));
                    continue;
                }

                messages.add(new AssistantMessage(chatMessage.getContent()));
            }

            messages.add(new UserMessage(message));

            String systemPrompt = chatPromptService.construirPromptSistema(
                    solicitaAyudaPantalla(message) ? contextoPantalla : null,
                    roles
            );
            Object[] tools = toolsFor(guardDecision.intent());
            String response = ejecutarConFallback(cliente -> cliente.prompt()
                    .system(systemPrompt)
                    .messages(messages)
                    .toolCallbacks(ToolCallbacks.from(tools))
                    .call()
                    .content());

            chatMemoryService.saveInteraction(session, message, response);
            registrarMetrica(sessionIdMetrica, usuario, message, response, true, null, calcularTiempoRespuestaMs(inicioMs));

            return new ChatResponse(session.getSessionId(), response);
        } catch (RuntimeException e) {
            registrarMetrica(sessionIdMetrica, usuario, message, null, false, e.getMessage(), calcularTiempoRespuestaMs(inicioMs));
            throw new ChatProcessingException(e);
        }
    }

    private <T> T ejecutarConFallback(java.util.function.Function<ChatClient, T> operacion) {
        try {
            return operacion.apply(chatClient);
        } catch (RuntimeException groqError) {
            if (geminiChatClient == null) {
                throw groqError;
            }
            return operacion.apply(geminiChatClient);
        }
    }

    private void registrarMetrica(
            String sessionId,
            String usuario,
            String mensaje,
            String respuesta,
            boolean exitosa,
            String mensajeError,
            Long tiempoRespuestaMs
    ) {
        try {
            iaChatMetricaService.registrarConsulta(
                    sessionId,
                    usuario,
                    mensaje,
                    respuesta,
                    exitosa,
                    mensajeError,
                    tiempoRespuestaMs
            );
        } catch (RuntimeException ignored) {
            // La métrica no debe romper la conversación principal.
        }
    }

    private Object[] toolsFor(ChatIntent intent) {
        return switch (intent) {
            case BUSCAR_ITEM -> new Object[]{itemTools};
            case CONSULTAR_MOVIMIENTO, CONSULTAR_HISTORIAL -> new Object[]{movimientoTools};
            case CONSULTAR_STOCK -> new Object[]{itemTools, inventarioStockTools};
            case CONSULTAR_CONSUMO_ANOMALO, CONSULTAR_EVOLUCION_CONSUMO,
                    CONSULTAR_PROYECCION_CONSUMO -> new Object[]{consumoTools};
            case AYUDA_PANTALLA -> new Object[]{soporteUsuarioTools};
            case CAPACIDADES_CHAT -> new Object[]{capacidadesTools};
            case FUERA_DE_CONTEXTO -> new Object[0];
        };
    }

    private void validarFrecuencia(String usuario) {
        long minuto = Instant.now().getEpochSecond() / 60;
        RateWindow actual = rateWindows.compute(usuario, (key, anterior) -> {
            if (anterior == null || anterior.minuto != minuto) {
                return new RateWindow(minuto, new AtomicInteger(1));
            }
            anterior.contador.incrementAndGet();
            return anterior;
        });
        if (actual.contador.get() > maxRequestsPerMinute) {
            throw new IllegalStateException("Se alcanzo el limite temporal de consultas del chat");
        }
    }

    private static final class RateWindow {
        private final long minuto;
        private final AtomicInteger contador;

        private RateWindow(long minuto, AtomicInteger contador) {
            this.minuto = minuto;
            this.contador = contador;
        }
    }

    private Long calcularTiempoRespuestaMs(long inicioMs) {
        return System.currentTimeMillis() - inicioMs;
    }

    private boolean solicitaAyudaPantalla(String message) {
        if (message == null) {
            return false;
        }

        String texto = message.toLowerCase();
        return texto.contains("pantalla")
                || texto.contains("boton")
                || texto.contains("botón")
                || texto.contains("aqui")
                || texto.contains("aquí")
                || texto.contains("modulo")
                || texto.contains("módulo");
    }
}
