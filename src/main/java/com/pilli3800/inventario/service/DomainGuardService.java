package com.pilli3800.inventario.service;

import com.pilli3800.inventario.data.dto.request.ia.ChatScreenContextRequest;
import com.pilli3800.inventario.data.dto.response.ia.IntentClassificationResult;
import com.pilli3800.inventario.data.models.chat.ChatMessage;
import com.pilli3800.inventario.data.models.enums.ChatIntent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DomainGuardService {

    private static final double MIN_CONFIDENCE = 0.50d;
    private static final String BLOCKED_RESPONSE = "\uD83D\uDE05 Ups! No estoy preparado para ayudarte con eso. ";
    private final IntentClassifierService intentClassifierService;

    public DomainGuardDecision evaluarConIntencion(
            String message,
            ChatScreenContextRequest contextoPantalla,
            List<ChatMessage> historialReciente
    ) {
        IntentClassificationResult classification = intentClassifierService.classify(
                message,
                contextoPantalla,
                historialReciente
        );

        if (classification == null || classification.intent() == null
                || classification.intent() == ChatIntent.FUERA_DE_CONTEXTO
                || !isSupportedChatIntent(classification.intent())
                || classification.confidence() < MIN_CONFIDENCE) {
            return new DomainGuardDecision(BLOCKED_RESPONSE, null);
        }

        return new DomainGuardDecision(null, classification.intent());
    }

    private boolean isSupportedChatIntent(ChatIntent intent) {
        return switch (intent) {
            case BUSCAR_ITEM, CONSULTAR_MOVIMIENTO, CONSULTAR_HISTORIAL,
                    CONSULTAR_STOCK, AYUDA_PANTALLA, CAPACIDADES_CHAT -> true;
            case CONSULTAR_CONSUMO_ANOMALO, CONSULTAR_EVOLUCION_CONSUMO,
                    CONSULTAR_PROYECCION_CONSUMO, FUERA_DE_CONTEXTO -> false;
        };
    }

    public String evaluar(
            String message,
            ChatScreenContextRequest contextoPantalla,
            List<ChatMessage> historialReciente
    ) {
        return evaluarConIntencion(message, contextoPantalla, historialReciente).blockedResponse();
    }

    public record DomainGuardDecision(String blockedResponse, ChatIntent intent) {
    }
}
