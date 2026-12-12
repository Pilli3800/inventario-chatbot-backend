package com.pilli3800.inventario.service;

import com.pilli3800.inventario.data.dto.request.ia.ChatScreenContextRequest;
import com.pilli3800.inventario.data.dto.response.ia.IntentClassificationResult;
import com.pilli3800.inventario.data.models.enums.ChatIntent;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DomainGuardServiceTest {

    @Mock
    private IntentClassifierService intentClassifierService;

    @InjectMocks
    private DomainGuardService domainGuardService;

    @Test
    void debeBloquearCuandoNoHayClasificacion() {
        when(intentClassifierService.classify(any(), any(), any())).thenReturn(null);

        String respuesta = domainGuardService.evaluar("hola", contexto(), List.of());

        assertEquals("😅 Ups! No estoy preparado para ayudarte con eso. ", respuesta);
    }

    @Test
    void debeBloquearCuandoLaIntencionEsFueraDeContexto() {
        when(intentClassifierService.classify(any(), any(), any())).thenReturn(
                new IntentClassificationResult(
                        ChatIntent.FUERA_DE_CONTEXTO,
                        0.99d,
                        "no",
                        null,
                        null,
                        null,
                        null
                )
        );

        String respuesta = domainGuardService.evaluar("hola", contexto(), List.of());

        assertEquals("😅 Ups! No estoy preparado para ayudarte con eso. ", respuesta);
    }

    @Test
    void debePermitirCuandoLaConfianzaEsSuficienteYLaIntencionEsValida() {
        when(intentClassifierService.classify(any(), any(), any())).thenReturn(
                new IntentClassificationResult(
                        ChatIntent.CONSULTAR_STOCK,
                        0.8d,
                        "ok",
                        null,
                        null,
                        null,
                        null
                )
        );

        assertNull(domainGuardService.evaluar("stock", contexto(), List.of()));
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
}
