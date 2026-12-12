package com.pilli3800.inventario.service;

import com.pilli3800.inventario.client.ClienteConsumoMl;
import com.pilli3800.inventario.data.dto.response.ml.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConsumoMlServiceTest {

    @Mock
    private ClienteConsumoMl clienteConsumoMl;

    @Test
    void debeDelegarAlClienteMl() {
        ConsumoMlService service = new ConsumoMlService(clienteConsumoMl);

        ConsumoAnomaliaResponse anomalias = new ConsumoAnomaliaResponse(null, null, 1, 1, List.of());
        ConsumoEvolucionResponse evolucion = new ConsumoEvolucionResponse(null, null, null, List.of());
        ConsumoProyeccionResponse proyeccion = new ConsumoProyeccionResponse(null, null, null, List.of(), null);
        List<AlertaMlDto> alertas = List.of(new AlertaMlDto(1L, "T", "D", "RT", "RC", null));

        when(clienteConsumoMl.obtenerAnomalias(7, 4, false)).thenReturn(anomalias);
        when(clienteConsumoMl.obtenerEvolucion("CUAD01", "ITM01", 30, false)).thenReturn(evolucion);
        when(clienteConsumoMl.obtenerProyeccion("ITM01", 60, 15)).thenReturn(proyeccion);
        when(clienteConsumoMl.obtenerAlertas(null, null, null, LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 31), 10))
                .thenReturn(alertas);

        assertSame(anomalias, service.obtenerAnomalias(7, 4, false));
        assertSame(evolucion, service.obtenerEvolucion("CUAD01", "ITM01", 30, false));
        assertSame(proyeccion, service.obtenerProyeccion("ITM01", 60, 15));
        assertSame(alertas, service.obtenerAlertas(null, null, null, LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 31), 10));
    }
}
