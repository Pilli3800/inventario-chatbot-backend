package com.pilli3800.inventario.tool.movimiento;

import com.pilli3800.inventario.data.dto.response.ItemHistorialMovimientoDto;
import com.pilli3800.inventario.data.dto.response.MovimientoInventarioDto;
import com.pilli3800.inventario.data.dto.response.general.CodigoNombreDto;
import com.pilli3800.inventario.service.ItemService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.time.Month;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MovimientoToolsTest {

    @Mock
    private ItemService itemService;

    private MovimientoTools tools;

    @BeforeEach
    void setUp() {
        tools = new MovimientoTools(itemService, "http://frontend/");
    }

    @Test
    void obtenerUltimoMovimiento() {
        when(itemService.getUltimoMovimientoItem("ITEM01")).thenReturn(movimiento());

        String texto = tools.obtenerUltimoMovimientoPorCodigoItem("ITEM01");

        assertTrue(texto.contains("ultimo movimiento"));
        assertTrue(texto.contains("detalle aqui"));
    }

    @Test
    void obtenerHistorialMovimiento() {
        when(itemService.getHistorialItem("ITEM01")).thenReturn(List.of(historial()));

        String texto = tools.obtenerHistorialMovimientoPorCodigoItem("ITEM01");

        assertTrue(texto.contains("Movimientos mas recientes del item"));
        assertTrue(texto.contains("SE"));
        assertFalse(texto.contains("|"));
    }

    private MovimientoInventarioDto movimiento() {
        return new MovimientoInventarioDto(
                1L,
                "ENTRADA",
                "ITEM01",
                "Martillo",
                2L,
                null,
                "SE",
                "USER01",
                null,
                new CodigoNombreDto("SERV01", "Servicio 1"),
                null,
                null,
                null,
                null,
                LocalDateTime.of(2026, Month.JUNE, 12, 14, 0),
                "Obs"
        );
    }

    private ItemHistorialMovimientoDto historial() {
        return new ItemHistorialMovimientoDto(
                1L,
                "ENTRADA",
                "ITEM01",
                "Martillo",
                2L,
                null,
                "SE",
                "USER01",
                null,
                new CodigoNombreDto("SERV01", "Servicio 1"),
                null,
                null,
                null,
                null,
                LocalDateTime.of(2026, Month.JUNE, 12, 14, 0),
                "Obs"
        );
    }
}
