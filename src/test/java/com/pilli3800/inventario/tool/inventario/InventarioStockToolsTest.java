package com.pilli3800.inventario.tool.inventario;

import com.pilli3800.inventario.service.InventarioSedeService;
import com.pilli3800.inventario.service.InventarioServicioService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InventarioStockToolsTest {

    @Mock
    private InventarioSedeService inventarioSedeService;

    @Mock
    private InventarioServicioService inventarioServicioService;

    @InjectMocks
    private InventarioStockTools tools;

    @Test
    void consultaStockEnSede() {
        when(inventarioSedeService.obtenerStockPorSede("SE", "ITEM01")).thenReturn(5L);

        String texto = tools.consultarStockDisponible("ITEM01", "SEDE", "SE");

        assertTrue(texto.contains("Si hay stock disponible"));
    }

    @Test
    void consultaStockEnServicioSinDisponibilidad() {
        when(inventarioServicioService.obtenerStockPorServicio("SERV01", "ITEM01")).thenReturn(0L);

        String texto = tools.consultarStockDisponible("ITEM01", "SERVICIO", "SERV01");

        assertTrue(texto.contains("No hay stock disponible"));
    }
}
