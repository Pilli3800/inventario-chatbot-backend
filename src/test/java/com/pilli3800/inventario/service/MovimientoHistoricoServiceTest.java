package com.pilli3800.inventario.service;

import com.pilli3800.inventario.data.dto.request.movimientos.MovimientoInventarioSearchRequest;
import com.pilli3800.inventario.data.dto.response.ItemMovimientosCantidadDto;
import com.pilli3800.inventario.data.dto.response.MovimientoHistoricoDashboardDto;
import com.pilli3800.inventario.data.dto.response.MovimientoHistoricoDashboardFechaTipoDto;
import com.pilli3800.inventario.data.dto.response.MovimientoHistoricoDashboardTipoDto;
import com.pilli3800.inventario.data.dto.response.MovimientoInventarioDto;
import com.pilli3800.inventario.data.dto.response.StockMovidoPorItemDto;
import com.pilli3800.inventario.data.models.Cuadrilla;
import com.pilli3800.inventario.data.models.InventarioSede;
import com.pilli3800.inventario.data.models.MovimientoInventario;
import com.pilli3800.inventario.data.models.Sede;
import com.pilli3800.inventario.data.models.enums.TipoMovimiento;
import com.pilli3800.inventario.data.models.item.Item;
import com.pilli3800.inventario.data.models.user.User;
import com.pilli3800.inventario.repository.CuadrillaRepository;
import com.pilli3800.inventario.repository.MovimientoInventarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MovimientoHistoricoServiceTest {

    @Mock
    private MovimientoInventarioRepository movimientoInventarioRepository;
    @Mock
    private CuadrillaRepository cuadrillaRepository;

    @InjectMocks
    private MovimientoHistoricoService movimientoHistoricoService;

    private MovimientoInventario movimiento;
    private Cuadrilla cuadrilla;

    @BeforeEach
    void setUp() {
        movimiento = movimientoBase();

        cuadrilla = new Cuadrilla();
        cuadrilla.setId(9L);
        cuadrilla.setCodigoCuadrilla("CUAD01");
    }

    @Test
    void debeObtenerMovimiento() {
        when(movimientoInventarioRepository.findById(1L)).thenReturn(Optional.of(movimiento));

        MovimientoInventarioDto dto = movimientoHistoricoService.getMovimiento(1L, false, "USER01");

        assertEquals(1L, dto.id());
        assertEquals("ITM001", dto.codigoItem());
        assertEquals("USER01", dto.usuario());
    }

    @Test
    void debeBloquearMovimientoParaJefeQueNoCoincide() {
        when(movimientoInventarioRepository.findById(1L)).thenReturn(Optional.of(movimiento));

        SecurityException exception = assertThrows(SecurityException.class, () ->
                movimientoHistoricoService.getMovimiento(1L, true, "OTRO"));

        assertEquals("No tiene permiso para ver este movimiento", exception.getMessage());
    }

    @Test
    void debeLanzarSiMovimientoNoExiste() {
        when(movimientoInventarioRepository.findById(1L)).thenReturn(Optional.empty());

        NoSuchElementException exception = assertThrows(NoSuchElementException.class, () ->
                movimientoHistoricoService.getMovimiento(1L, false, "USER01"));

        assertEquals("Movimiento no encontrado", exception.getMessage());
    }

    @Test
    void debeObtenerMovimientosSinCuadrilla() {
        Pageable pageable = PageRequest.of(0, 10);
        when(movimientoInventarioRepository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(movimiento), pageable, 1));

        Page<MovimientoInventarioDto> page = movimientoHistoricoService.getMovimientos(
                new MovimientoInventarioSearchRequest(
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null
                ),
                pageable
        );

        assertEquals(1, page.getTotalElements());
        assertEquals("ITM001", page.getContent().get(0).codigoItem());
    }

    @Test
    void debeObtenerMovimientosConCuadrilla() {
        Pageable pageable = PageRequest.of(0, 10);
        when(cuadrillaRepository.findByCodigoCuadrilla("CUAD01")).thenReturn(Optional.of(cuadrilla));
        when(movimientoInventarioRepository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(movimiento), pageable, 1));

        Page<MovimientoInventarioDto> page = movimientoHistoricoService.getMovimientos(
                new MovimientoInventarioSearchRequest(
                        null,
                        null,
                        null,
                        null,
                        null,
                        "CUAD01",
                        null,
                        null,
                        null
                ),
                pageable
        );

        assertEquals(1, page.getTotalElements());
        assertEquals("ITM001", page.getContent().get(0).codigoItem());
    }

    @Test
    void debeRechazarCuadrillaInexistenteEnBusqueda() {
        Pageable pageable = PageRequest.of(0, 10);
        when(cuadrillaRepository.findByCodigoCuadrilla("CUAD01")).thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                movimientoHistoricoService.getMovimientos(
                        new MovimientoInventarioSearchRequest(
                                null,
                                null,
                                null,
                                null,
                                null,
                                "CUAD01",
                                null,
                                null,
                                null
                        ),
                        pageable
                ));

        assertEquals("No existe cuadrilla con código CUAD01", exception.getMessage());
    }

    @Test
    void debeGenerarDashboardSinFechas() {
        when(movimientoInventarioRepository.contarPorTipoMovimientoDashboard(
                any(), any(), any(), any(), any()
        )).thenReturn(List.of(
                new MovimientoHistoricoDashboardTipoDto(TipoMovimiento.COMPRA, 2L),
                new MovimientoHistoricoDashboardTipoDto(TipoMovimiento.ENTRADA, 1L)
        ));
        when(movimientoInventarioRepository.contarMovimientosTrazablesDashboard(
                any(), any(), any(), any(), any()
        )).thenReturn(2L);

        MovimientoHistoricoDashboardDto dashboard = movimientoHistoricoService.getDashboard(
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2025, 1, 31),
                "USER01",
                "CUAD01",
                "SERV01",
                false
        );

        assertEquals(3L, dashboard.total());
        assertEquals(2L, dashboard.compra());
        assertEquals(1L, dashboard.entrada());
        assertEquals(2L, dashboard.movimientosTrazables());
        assertEquals(66.67, dashboard.nivelTrazabilidad(), 0.01);
        assertNull(dashboard.porFecha());
    }

    @Test
    void debeGenerarDashboardConFechas() {
        when(movimientoInventarioRepository.contarPorTipoMovimientoDashboard(
                any(), any(), any(), any(), any()
        )).thenReturn(List.of());
        when(movimientoInventarioRepository.contarMovimientosTrazablesDashboard(
                any(), any(), any(), any(), any()
        )).thenReturn(0L);
        when(movimientoInventarioRepository.contarPorFechaYTipoMovimientoDashboard(
                any(), any(), any(), any(), any()
        )).thenReturn(List.of(
                new MovimientoHistoricoDashboardFechaTipoDto(
                        LocalDate.of(2025, 1, 10),
                        TipoMovimiento.COMPRA,
                        1L
                )
        ));

        MovimientoHistoricoDashboardDto dashboard = movimientoHistoricoService.getDashboard(
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2025, 1, 31),
                null,
                null,
                null,
                true
        );

        assertEquals(0L, dashboard.total());
        assertEquals(0.0, dashboard.nivelTrazabilidad());
        assertNotNull(dashboard.porFecha());
        assertEquals(1, dashboard.porFecha().size());
        assertEquals(LocalDate.of(2025, 1, 10), dashboard.porFecha().get(0).fecha());
    }

    @Test
    void debeExportarHistoricoAExcel() throws Exception {
        when(movimientoInventarioRepository.findAll(any(Specification.class)))
                .thenReturn(List.of(movimiento));

        byte[] contenido = movimientoHistoricoService.exportHistoricoToExcel(
                new MovimientoInventarioSearchRequest(
                        "ITM001",
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null
                )
        );

        assertTrue(contenido.length > 0);
    }

    @Test
    void debeObtenerStockMovidoPorItem() {
        when(movimientoInventarioRepository.obtenerStockMovidoPorItem(
                any(LocalDateTime.class),
                any(LocalDateTime.class)
        )).thenReturn(List.of(new StockMovidoPorItemDto("ITM001", "Item Uno", 7L)));
        when(movimientoInventarioRepository.obtenerStockMovidoPorItem(
                eq("ITM001"),
                any(LocalDateTime.class),
                any(LocalDateTime.class)
        )).thenReturn(new StockMovidoPorItemDto("ITM001", "Item Uno", 7L));
        when(movimientoInventarioRepository.obtenerItemsConMasMovimientos(
                any(LocalDateTime.class),
                any(LocalDateTime.class)
        )).thenReturn(List.of(new ItemMovimientosCantidadDto("ITM001", "Item Uno", 4L)));

        List<StockMovidoPorItemDto> stock = movimientoHistoricoService.obtenerStockMovidoPorItem(
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2025, 1, 31)
        );
        StockMovidoPorItemDto stockItem = movimientoHistoricoService.obtenerStockMovidoPorItem(
                "ITM001",
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2025, 1, 31)
        );
        List<ItemMovimientosCantidadDto> masMovimientos = movimientoHistoricoService.obtenerItemsConMasMovimientos(
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2025, 1, 31)
        );

        assertEquals(1, stock.size());
        assertEquals(7L, stockItem.totalMovido());
        assertEquals(4L, masMovimientos.get(0).cantidadMovimientos());
    }

    private MovimientoInventario movimientoBase() {
        Item item = new Item();
        item.setId(1L);
        item.setCodigoItem("ITM001");
        item.setNombre("Item Uno");
        item.setEnabled(true);

        Sede sede = new Sede();
        sede.setId(1L);
        sede.setCodigo("SE01");
        sede.setNombre("Sede 01");
        sede.setEnabled(true);

        InventarioSede inventario = new InventarioSede();
        inventario.setId(1L);
        inventario.setItem(item);
        inventario.setSede(sede);
        inventario.setStock(5L);

        User usuario = new User();
        usuario.setId(1L);
        usuario.setIdentUsuario("USER01");
        usuario.setNombres("Nombre");
        usuario.setApellidos("Apellido");
        usuario.setDni("12345678");
        usuario.setEnabled(true);

        MovimientoInventario movimiento = new MovimientoInventario();
        movimiento.setId(1L);
        movimiento.setTipoMovimiento(TipoMovimiento.COMPRA);
        movimiento.setCantidad(5L);
        movimiento.setFechaMovimiento(LocalDateTime.of(2025, 1, 10, 8, 30));
        movimiento.setUsuario(usuario);
        movimiento.setInventarioOrigen(inventario);
        movimiento.setObservaciones("Obs");
        return movimiento;
    }
}
