package com.pilli3800.inventario.tool.consumo;

import com.pilli3800.inventario.data.dto.response.ml.ConsumoAnomaliaDto;
import com.pilli3800.inventario.data.dto.response.ml.ConsumoAnomaliaResponse;
import com.pilli3800.inventario.data.dto.response.ml.ConsumoCriterioDto;
import com.pilli3800.inventario.data.dto.response.ml.ConsumoEvolucionDto;
import com.pilli3800.inventario.data.dto.response.ml.ConsumoEvolucionResponse;
import com.pilli3800.inventario.data.dto.response.ml.ConsumoPeriodoAnalizadoDto;
import com.pilli3800.inventario.data.dto.response.ml.ConsumoProyeccionDto;
import com.pilli3800.inventario.data.dto.response.ml.ConsumoProyeccionResponse;
import com.pilli3800.inventario.service.ConsumoMlService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConsumoToolsTest {

    @Mock
    private ConsumoMlService consumoMlService;

    @InjectMocks
    private ConsumoTools consumoTools;

    @Test
    void debeMostrarMensajeCuandoNoHayAnomalias() {
        when(consumoMlService.obtenerAnomalias(any(), any(), anyBoolean())).thenReturn(
                new ConsumoAnomaliaResponse(
                        criterio(),
                        periodo(),
                        10,
                        0,
                        List.of()
                )
        );

        String respuesta = consumoTools.obtenerAnomaliasConsumoRecientes(7);

        assertTrue(respuesta.contains("No se encontraron resultados de consumo"));
    }

    @Test
    void debeFormatearAnomaliasCuandoExistenResultados() {
        when(consumoMlService.obtenerAnomalias(any(), any(), anyBoolean())).thenReturn(
                new ConsumoAnomaliaResponse(
                        criterio(),
                        periodo(),
                        10,
                        1,
                        List.of(
                                new ConsumoAnomaliaDto(
                                        "CUA-1",
                                        "ITEM-1",
                                        "Item uno",
                                        8.0,
                                        2.0,
                                        1.0,
                                        3.0,
                                        0.9,
                                        true,
                                        "Consumo alto"
                                )
                        )
                )
        );

        String respuesta = consumoTools.obtenerAnomaliasConsumoRecientes(7);

        assertTrue(respuesta.contains("CUA-1"));
        assertTrue(respuesta.contains("ITEM-1"));
        assertTrue(respuesta.contains("historial"));
    }

    @Test
    void debeMostrarMensajeCuandoNoHayEvolucion() {
        when(consumoMlService.obtenerEvolucion(any(), any(), any(), anyBoolean())).thenReturn(
                new ConsumoEvolucionResponse(
                        criterio(),
                        periodo(),
                        new ConsumoEvolucionResponse.Resumen(10.0, 1.0, 0.5, 1),
                        List.of()
                )
        );

        String respuesta = consumoTools.obtenerEvolucionConsumoPorCuadrillaEItem("CUA-1", "ITEM-1", 7);

        assertTrue(respuesta.contains("No se encontro evolucion de consumo"));
    }

    @Test
    void debeFormatearEvolucionYProyeccion() {
        when(consumoMlService.obtenerEvolucion(any(), any(), any(), anyBoolean())).thenReturn(
                new ConsumoEvolucionResponse(
                        criterio(),
                        periodo(),
                        new ConsumoEvolucionResponse.Resumen(10.0, 1.0, 0.5, 1),
                        List.of(
                                new ConsumoEvolucionDto(
                                        "2024-01-01",
                                        2.0,
                                        1.0,
                                        0.2,
                                        true,
                                        "evento"
                                )
                        )
                )
        );

        when(consumoMlService.obtenerProyeccion(any(), any(), any())).thenReturn(
                new ConsumoProyeccionResponse(
                        criterio(),
                        periodo(),
                        new ConsumoProyeccionResponse.Resumen(1.5, 0.2),
                        List.of(
                                new ConsumoProyeccionDto("2024-01-01", 1.0, "lineal", "a"),
                                new ConsumoProyeccionDto("2024-01-02", 2.0, "lineal", "b")
                        ),
                        "explicacion"
                )
        );

        String evolucion = consumoTools.obtenerEvolucionConsumoPorCuadrillaEItem("CUA-1", "ITEM-1", 7);
        String proyeccion = consumoTools.obtenerProyeccionConsumo("ITEM-1", 7, 3);

        assertTrue(evolucion.contains("Evolucion del consumo"));
        assertTrue(proyeccion.contains("Proyeccion simple de consumo"));
    }

    private ConsumoCriterioDto criterio() {
        return new ConsumoCriterioDto("media", 7, 4, 2.0, 30, 7, "tendencia", "evento");
    }

    private ConsumoPeriodoAnalizadoDto periodo() {
        return new ConsumoPeriodoAnalizadoDto("2024-01-01", "2024-01-07", "CUA-1", "ITEM-1");
    }
}
