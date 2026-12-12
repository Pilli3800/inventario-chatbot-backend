package com.pilli3800.inventario.controller;

import com.pilli3800.inventario.data.dto.request.*;
import com.pilli3800.inventario.data.dto.request.conteofisico.ConteoFisicoCreateRequest;
import com.pilli3800.inventario.data.dto.request.conteofisico.ConteoFisicoDetalleRequest;
import com.pilli3800.inventario.data.dto.request.movimientos.MovimientoInventarioCreateRequest;
import com.pilli3800.inventario.data.dto.request.solicituditems.*;
import com.pilli3800.inventario.data.models.enums.TipoInventarioConteo;
import com.pilli3800.inventario.data.models.enums.TipoItem;
import com.pilli3800.inventario.data.models.enums.TipoMovimiento;
import com.pilli3800.inventario.service.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WorkflowControllersTest {

    @Mock private ProveedorService proveedorService;
    @Mock private ItemService itemService;
    @Mock private InventarioSedeService inventarioSedeService;
    @Mock private InventarioServicioService inventarioServicioService;
    @Mock private MovimientoInventarioService movimientoInventarioService;
    @Mock private MovimientoHistoricoService movimientoHistoricoService;
    @Mock private SolicitudItemsService solicitudItemsService;
    @Mock private FacturaCompraService facturaCompraService;
    @Mock private ConteoFisicoService conteoFisicoService;
    @Mock private CuadrillaService cuadrillaService;
    @Mock private ValeSalidaService valeSalidaService;
    @Mock private ComprobanteDevolucionService comprobanteDevolucionService;
    @Mock private ConsumoMlService consumoMlService;

    @Test
    void proveedorController() throws Exception {
        ProveedorController controller = new ProveedorController(proveedorService);
        when(proveedorService.getProveedor("PROV01")).thenReturn(null);
        when(proveedorService.createProveedor(any())).thenReturn(null);
        when(proveedorService.updateProveedor(anyString(), any())).thenReturn(null);
        when(proveedorService.exportProveedoresToExcel(any())).thenReturn(new byte[] {1});
        when(proveedorService.exportProveedoresToExcelAuditoria(any())).thenReturn(new byte[] {2});

        assertEquals("/api/logistica/proveedores/PROV01", controller.getProveedor("PROV01").path());
        assertEquals(201, controller.createProveedor(new ProveedorCreateRequest(null, null, null, null, null)).status());
        assertEquals(200, controller.updateProveedor("PROV01", new ProveedorUpdateRequest(null, null, null, null, null, null)).status());
        assertEquals("Proveedor desactivado", controller.disableProveedor("PROV01").content());
        assertEquals("Proveedor activado", controller.enableProveedor("PROV01").content());
        assertArrayEquals(new byte[] {1}, controller.exportProveedoresExcel(null, null, null, null).getBody());
        assertArrayEquals(new byte[] {2}, controller.exportProveedoresExcelAuditoria(null, null, null, null).getBody());
    }

    @Test
    void itemInventarioYMovimientoControllers() throws Exception {
        ItemController itemController = new ItemController(itemService);
        InventarioSedeController inventarioSedeController = new InventarioSedeController(inventarioSedeService);
        InventarioServicioController inventarioServicioController = new InventarioServicioController(inventarioServicioService);
        MovimientoInventarioController movimientoInventarioController = new MovimientoInventarioController(movimientoInventarioService);

        when(itemService.getItem("ITM01")).thenReturn(null);
        when(itemService.getHistorialItem("ITM01")).thenReturn(List.of());
        when(itemService.createItem(any())).thenReturn(null);
        when(itemService.updateItem(anyString(), any())).thenReturn(null);
        when(itemService.exportItemsToExcel(any())).thenReturn(new byte[] {3});

        assertEquals("/api/logistica/items/ITM01", itemController.getItem("ITM01").path());
        assertEquals("/api/logistica/items/ITM01/historial", itemController.getHistorialItem("ITM01").path());
        assertEquals(201, itemController.createItem(new ItemCreateRequest(TipoItem.MATERIAL, "A", null, "ITM01", 1L, null)).status());
        assertEquals(200, itemController.updateItem("ITM01", new ItemUpdateRequest(null, null, null, null, null, null)).status());
        assertEquals("Item desactivado", itemController.disableItem("ITM01").content());
        assertEquals("Item activado", itemController.enableItem("ITM01").content());
        assertArrayEquals(new byte[] {3}, itemController.exportItemsExcel(null, null, null, null).getBody());

        assertEquals(201, inventarioSedeController.asignarItemASede(new InventarioSedeCreateRequest("ITM01", "SE01")).status());
        assertEquals(200, inventarioSedeController.eliminarAsignacion(1L).status());

        assertEquals(201, inventarioServicioController.asignarItemAServicio(new InventarioServicioCreateRequest("ITM01", "SERV01")).status());
        assertEquals(200, inventarioServicioController.eliminarAsignacion(1L).status());

        assertEquals(201, movimientoInventarioController.registrarMovimiento(new MovimientoInventarioCreateRequest(TipoMovimiento.ENTRADA, "ITM01", null, "SE01", null, null, null, null, null, null, 1L, null, null)).status());
    }

    @Test
    void movimientoHistoricoSolicitudFacturaConteoYOtrosControllers() throws Exception {
        MovimientoHistoricoController historicoController = new MovimientoHistoricoController(movimientoHistoricoService);
        SolicitudItemsController solicitudController = new SolicitudItemsController(solicitudItemsService);
        FacturaCompraController facturaController = new FacturaCompraController(facturaCompraService);
        ConteoFisicoController conteoController = new ConteoFisicoController(conteoFisicoService);
        CuadrillaController cuadrillaController = new CuadrillaController(cuadrillaService);
        ValeSalidaController valeSalidaController = new ValeSalidaController(valeSalidaService);
        ComprobanteDevolucionController comprobanteController = new ComprobanteDevolucionController(comprobanteDevolucionService);
        ConsumoMlController consumoMlController = new ConsumoMlController(consumoMlService);

        UsernamePasswordAuthenticationToken authAdmin = new UsernamePasswordAuthenticationToken(
                "USER01",
                "x",
                List.of(new SimpleGrantedAuthority("ROLE_ADMINISTRACION"))
        );
        UsernamePasswordAuthenticationToken authJefe = new UsernamePasswordAuthenticationToken(
                "USER02",
                "x",
                List.of(new SimpleGrantedAuthority("ROLE_JEFE_CUADRILLA"))
        );

        when(movimientoHistoricoService.getDashboard(any(), any(), any(), any(), any(), anyBoolean())).thenReturn(null);
        when(movimientoHistoricoService.getMovimientos(any(), any())).thenReturn(Page.empty());
        when(movimientoHistoricoService.exportHistoricoToExcel(any())).thenReturn(new byte[] {7});
        when(movimientoHistoricoService.obtenerStockMovidoPorItem(any(), any())).thenReturn(List.of());
        when(movimientoHistoricoService.obtenerItemsConMasMovimientos(any(), any())).thenReturn(List.of());
        when(movimientoHistoricoService.obtenerStockMovidoPorItem(anyString(), any(), any())).thenReturn(null);

        when(solicitudItemsService.getSolicitudes(any(), any())).thenReturn(Page.empty());
        when(solicitudItemsService.getDashboard(any(), any(), any(), any(), any(), anyBoolean())).thenReturn(null);
        when(solicitudItemsService.getSolicitud(1L)).thenReturn(null);
        when(solicitudItemsService.crearSolicitud(any())).thenReturn(null);
        when(solicitudItemsService.devolverSolicitud(any(), any())).thenReturn(null);
        when(solicitudItemsService.cerrarSinDevolucion(any(), any())).thenReturn(null);

        when(facturaCompraService.getFacturas(any(), any())).thenReturn(Page.empty());
        when(facturaCompraService.getFactura("PROV01", "001")).thenReturn(null);
        when(facturaCompraService.createFactura(any())).thenReturn(null);

        when(conteoFisicoService.crearConteo(any())).thenReturn(null);
        when(conteoFisicoService.getConteos(any(), any())).thenReturn(Page.empty());
        when(conteoFisicoService.getDashboard(any(), any(), any(), any(), any())).thenReturn(null);
        when(conteoFisicoService.getConteo(1L)).thenReturn(null);
        when(conteoFisicoService.generarPdfConteo(1L)).thenReturn(new byte[] {8});
        when(conteoFisicoService.generarExcelConteo(1L)).thenReturn(new byte[] {9});

        when(cuadrillaService.getCuadrilla("CUAD01")).thenReturn(null);
        when(cuadrillaService.getCuadrillas(any(), any())).thenReturn(Page.empty());

        when(valeSalidaService.generarValeParaSolicitud(1L)).thenReturn(null);
        when(valeSalidaService.getVale(1L)).thenReturn(null);
        when(valeSalidaService.getValePorSolicitud(1L)).thenReturn(null);

        when(comprobanteDevolucionService.generarComprobanteParaSolicitud(1L)).thenReturn(null);
        when(comprobanteDevolucionService.getComprobante(1L)).thenReturn(null);
        when(comprobanteDevolucionService.getComprobantePorSolicitud(1L)).thenReturn(null);

        when(consumoMlService.obtenerAnomalias(any(), any(), anyBoolean())).thenReturn(null);
        when(consumoMlService.obtenerEvolucion(anyString(), anyString(), any(), anyBoolean())).thenReturn(null);
        when(consumoMlService.obtenerProyeccion(anyString(), any(), any())).thenReturn(null);
        when(consumoMlService.obtenerAlertas(any(), any(), any(), any(), any(), any())).thenReturn(List.of());

        assertEquals(200, historicoController.getDashboard(null, null, null, null, null, false, authAdmin).status());
        assertTrue(historicoController.getHistorico(null, null, null, null, null, null, null, null, null, PageRequest.of(0, 10), authAdmin).content().isEmpty());
        assertArrayEquals(new byte[] {7}, historicoController.exportHistoricoExcel(null, null, null, null, null, null, null, null, null).getBody());
        assertTrue(historicoController.getStockMovidoPorItem(null, null).isEmpty());
        assertTrue(historicoController.getItemsConMasMovimientos(null, null).isEmpty());
        assertNull(historicoController.getStockMovidoPorItemPorItem("ITM01", null, null));

        assertEquals(201, solicitudController.crearSolicitud(new SolicitudItemsCreateRequest("CUAD01", "SERV01", null, List.of(new SolicitudItemsDetalleRequest("ITM01", 1L)))).status());
        assertTrue(solicitudController.getSolicitudes(null, null, null, null, null, null, PageRequest.of(0, 10)).content().isEmpty());
        assertEquals(200, solicitudController.getDashboard(null, null, null, null, null, false).status());
        assertEquals(200, solicitudController.getSolicitud(1L).status());
        assertEquals(200, solicitudController.aprobarSolicitud(1L, new SolicitudItemsAprobarRequest(null)).status());
        assertEquals(200, solicitudController.rechazarSolicitud(1L, new SolicitudItemsRechazarRequest(null)).status());
        assertEquals(200, solicitudController.entregarSolicitud(1L, new SolicitudItemsEntregarRequest(null)).status());
        assertEquals(200, solicitudController.devolverSolicitud(1L, new SolicitudItemsDevolverRequest(null, List.of(new SolicitudItemsDetalleRequest("ITM01", 1L)))).status());
        assertEquals(200, solicitudController.cerrarSinDevolucion(1L, new SolicitudItemsCerrarSinDevolucionRequest(null)).status());

        assertTrue(facturaController.getFacturas(null, null, PageRequest.of(0, 10)).content().isEmpty());
        assertEquals(200, facturaController.getFactura("PROV01", "001").status());
        assertEquals(201, facturaController.createFactura(new FacturaCompraCreateRequest("PROV01", null, null, null, null, null)).status());

        assertEquals(201, conteoController.crearConteo(new ConteoFisicoCreateRequest(TipoInventarioConteo.SEDE, "SE01", null, List.of(new ConteoFisicoDetalleRequest("ITM01", 1L, 1L, null)))).status());
        assertEquals(200, conteoController.getDashboard(null, null, null, null, null).status());
        assertEquals(200, conteoController.getConteo(1L).status());
        assertArrayEquals(new byte[] {8}, conteoController.descargarPdf(1L).getBody());
        assertArrayEquals(new byte[] {9}, conteoController.descargarExcel(1L).getBody());
        assertTrue(conteoController.getConteos(null, null, null, null, null, PageRequest.of(0, 10)).content().isEmpty());

        assertEquals("/api/logistica/cuadrillas/{codigoCuadrilla}", cuadrillaController.getCuadrilla("CUAD01").path());
        assertTrue(cuadrillaController.getCuadrillas(null, null, null, PageRequest.of(0, 5)).content().isEmpty());

        assertEquals(201, valeSalidaController.generarValePorSolicitud(1L).status());
        assertEquals(200, valeSalidaController.getVale(1L).status());
        assertEquals(200, valeSalidaController.getValePorSolicitud(1L).status());

        assertEquals(201, comprobanteController.generarComprobantePorSolicitud(1L).status());
        assertEquals(200, comprobanteController.getComprobante(1L).status());
        assertEquals(200, comprobanteController.getComprobantePorSolicitud(1L).status());

        assertEquals(200, consumoMlController.getAnomalias(7, 4, false).status());
        assertEquals(200, consumoMlController.getEvolucion("CUAD01", "ITM01", 30, false).status());
        assertEquals(200, consumoMlController.getProyeccion("ITM01", 60, 15).status());
        assertEquals(200, consumoMlController.getAlertas(null, null, null, null, null, null, null, null).status());
    }
}
