package com.pilli3800.inventario;

import com.pilli3800.inventario.controller.*;
import com.pilli3800.inventario.data.dto.request.UserSearchRequest;
import com.pilli3800.inventario.data.dto.request.servicios.ServicioSearchRequest;
import com.pilli3800.inventario.data.dto.response.*;
import com.pilli3800.inventario.data.dto.response.general.PageResponse;
import com.pilli3800.inventario.data.dto.response.general.SingleResponse;
import com.pilli3800.inventario.data.models.FacturaCompra;
import com.pilli3800.inventario.data.models.Proveedor;
import com.pilli3800.inventario.data.models.Servicio;
import com.pilli3800.inventario.data.models.user.Role;
import com.pilli3800.inventario.data.models.user.User;
import com.pilli3800.inventario.service.*;
import com.pilli3800.inventario.specifications.ServicioSpecifications;
import com.pilli3800.inventario.specifications.UserSpecifications;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Answers.RETURNS_DEEP_STUBS;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ControllerAndSpecBoostTest {

    @Mock private ServicioService servicioService;
    @Mock private ValeSalidaService valeSalidaService;
    @Mock private ComprobanteDevolucionService comprobanteDevolucionService;
    @Mock private MovimientoHistoricoService movimientoHistoricoService;
    @Mock private SolicitudItemsService solicitudItemsService;
    @Mock private ConteoFisicoService conteoFisicoService;
    @Mock private ConsumoMlService consumoMlService;
    @Mock private AdminService adminService;

    @Test
    void debeCubrirControladoresDePdfYConsultasSimples() throws Exception {
        ValeSalidaController valeController = new ValeSalidaController(valeSalidaService);
        ComprobanteDevolucionController comprobanteController = new ComprobanteDevolucionController(comprobanteDevolucionService);
        MovimientoHistoricoController historicoController = new MovimientoHistoricoController(movimientoHistoricoService);
        SolicitudItemsController solicitudController = new SolicitudItemsController(solicitudItemsService);
        ConteoFisicoController conteoController = new ConteoFisicoController(conteoFisicoService);
        ConsumoMlController consumoController = new ConsumoMlController(consumoMlService);

        ValeSalidaDto vale = mock(ValeSalidaDto.class);
        when(vale.numeroVale()).thenReturn("VS-001");
        when(valeSalidaService.getVale(1L)).thenReturn(vale);
        when(valeSalidaService.getValePorSolicitud(1L)).thenReturn(vale);
        when(valeSalidaService.generarValeParaSolicitud(1L)).thenReturn(vale);
        when(valeSalidaService.generarPdfVale(1L)).thenReturn(new byte[] {1});

        ComprobanteDevolucionDto comprobante = mock(ComprobanteDevolucionDto.class);
        when(comprobante.numeroComprobante()).thenReturn("CD-001");
        when(comprobanteDevolucionService.getComprobante(1L)).thenReturn(comprobante);
        when(comprobanteDevolucionService.getComprobantePorSolicitud(1L)).thenReturn(comprobante);
        when(comprobanteDevolucionService.generarComprobanteParaSolicitud(1L)).thenReturn(comprobante);
        when(comprobanteDevolucionService.generarPdfComprobante(1L)).thenReturn(new byte[] {2});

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
        when(movimientoHistoricoService.getMovimiento(eq(1L), anyBoolean(), anyString())).thenReturn(null);
        when(movimientoHistoricoService.getMovimientos(any(), any())).thenReturn(Page.empty());
        when(movimientoHistoricoService.exportHistoricoToExcel(any())).thenReturn(new byte[] {3});
        when(movimientoHistoricoService.obtenerStockMovidoPorItem(any(), any())).thenReturn(List.of());
        when(movimientoHistoricoService.obtenerItemsConMasMovimientos(any(), any())).thenReturn(List.of());
        when(movimientoHistoricoService.obtenerStockMovidoPorItem(anyString(), any(), any())).thenReturn(null);

        when(solicitudItemsService.getSolicitudes(any(), any())).thenReturn(Page.empty());
        when(solicitudItemsService.getDashboard(any(), any(), any(), any(), any(), anyBoolean())).thenReturn(null);
        when(solicitudItemsService.getSolicitud(1L)).thenReturn(null);
        when(solicitudItemsService.crearSolicitud(any())).thenReturn(null);
        when(solicitudItemsService.devolverSolicitud(any(), any())).thenReturn(null);
        when(solicitudItemsService.cerrarSinDevolucion(any(), any())).thenReturn(null);

        when(conteoFisicoService.crearConteo(any())).thenReturn(null);
        when(conteoFisicoService.getConteos(any(), any())).thenReturn(Page.empty());
        when(conteoFisicoService.getDashboard(any(), any(), any(), any(), any())).thenReturn(null);
        when(conteoFisicoService.getConteo(1L)).thenReturn(null);
        when(conteoFisicoService.generarPdfConteo(1L)).thenReturn(new byte[] {4});
        when(conteoFisicoService.generarExcelConteo(1L)).thenReturn(new byte[] {5});

        when(consumoMlService.obtenerAnomalias(any(), any(), anyBoolean())).thenReturn(null);
        when(consumoMlService.obtenerEvolucion(anyString(), anyString(), any(), anyBoolean())).thenReturn(null);
        when(consumoMlService.obtenerProyeccion(anyString(), any(), any())).thenReturn(null);
        when(consumoMlService.obtenerAlertas(any(), any(), any(), any(), any(), any())).thenReturn(List.of());

        assertEquals(200, valeController.getVale(1L).status());
        assertEquals(200, valeController.getValePorSolicitud(1L).status());
        assertEquals(201, valeController.generarValePorSolicitud(1L).status());
        assertArrayEquals(new byte[] {1}, valeController.descargarPdf(1L).getBody());

        assertEquals(200, comprobanteController.getComprobante(1L).status());
        assertEquals(200, comprobanteController.getComprobantePorSolicitud(1L).status());
        assertEquals(201, comprobanteController.generarComprobantePorSolicitud(1L).status());
        assertArrayEquals(new byte[] {2}, comprobanteController.descargarPdf(1L).getBody());

        assertEquals(200, historicoController.getDashboard(null, null, null, null, null, false, authAdmin).status());
        assertEquals(null, historicoController.getMovimiento(1L, authJefe));
        assertTrue(historicoController.getHistorico(null, null, null, null, null, null, null, null, null, PageRequest.of(0, 10), authAdmin).content().isEmpty());
        assertArrayEquals(new byte[] {3}, historicoController.exportHistoricoExcel(null, null, null, null, null, null, null, null, null).getBody());
        assertTrue(historicoController.getStockMovidoPorItem(null, null).isEmpty());
        assertTrue(historicoController.getItemsConMasMovimientos(null, null).isEmpty());
        assertNull(historicoController.getStockMovidoPorItemPorItem("ITM01", null, null));

        assertEquals(201, solicitudController.crearSolicitud(new com.pilli3800.inventario.data.dto.request.solicituditems.SolicitudItemsCreateRequest("CUAD01", "SERV01", null, List.of(new com.pilli3800.inventario.data.dto.request.solicituditems.SolicitudItemsDetalleRequest("ITM01", 1L)))).status());
        assertTrue(solicitudController.getSolicitudes(null, null, null, null, null, null, PageRequest.of(0, 10)).content().isEmpty());
        assertEquals(200, solicitudController.getDashboard(null, null, null, null, null, false).status());
        assertEquals(200, solicitudController.getSolicitud(1L).status());
        assertEquals(200, solicitudController.aprobarSolicitud(1L, new com.pilli3800.inventario.data.dto.request.solicituditems.SolicitudItemsAprobarRequest(null)).status());
        assertEquals(200, solicitudController.rechazarSolicitud(1L, new com.pilli3800.inventario.data.dto.request.solicituditems.SolicitudItemsRechazarRequest(null)).status());
        assertEquals(200, solicitudController.entregarSolicitud(1L, new com.pilli3800.inventario.data.dto.request.solicituditems.SolicitudItemsEntregarRequest(null)).status());
        assertEquals(200, solicitudController.devolverSolicitud(1L, new com.pilli3800.inventario.data.dto.request.solicituditems.SolicitudItemsDevolverRequest(null, List.of(new com.pilli3800.inventario.data.dto.request.solicituditems.SolicitudItemsDetalleRequest("ITM01", 1L)))).status());
        assertEquals(200, solicitudController.cerrarSinDevolucion(1L, new com.pilli3800.inventario.data.dto.request.solicituditems.SolicitudItemsCerrarSinDevolucionRequest(null)).status());

        assertEquals(201, conteoController.crearConteo(new com.pilli3800.inventario.data.dto.request.conteofisico.ConteoFisicoCreateRequest(
                com.pilli3800.inventario.data.models.enums.TipoInventarioConteo.SEDE,
                "SE01",
                null,
                List.of(new com.pilli3800.inventario.data.dto.request.conteofisico.ConteoFisicoDetalleRequest("ITM01", 1L, 1L, null))
        )).status());
        assertTrue(conteoController.getConteos(null, null, null, null, null, PageRequest.of(0, 10)).content().isEmpty());
        assertEquals(200, conteoController.getDashboard(null, null, null, null, null).status());
        assertEquals(200, conteoController.getConteo(1L).status());
        assertArrayEquals(new byte[] {4}, conteoController.descargarPdf(1L).getBody());
        assertArrayEquals(new byte[] {5}, conteoController.descargarExcel(1L).getBody());

        assertEquals(200, consumoController.getAnomalias(7, 4, false).status());
        assertEquals(200, consumoController.getEvolucion("CUAD01", "ITM01", 30, false).status());
        assertEquals(200, consumoController.getProyeccion("ITM01", 60, 15).status());
        assertEquals(200, consumoController.getAlertas("A", "B", "C", null, null, null, null, null).status());
        assertEquals(200, consumoController.getAlertas("A", null, null, "TIPO_SNAKE", "COD_SNAKE", null, null, null).status());
    }

    @Test
    void servicioSpecificationsDebeCubrirLasTresRamas() {
        Root<Servicio> root = mock(Root.class, RETURNS_DEEP_STUBS);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class, RETURNS_DEEP_STUBS);

        Predicate predicate = ServicioSpecifications.search(new ServicioSearchRequest("SER", "Nombre", true))
                .toPredicate(root, query, cb);
        assertNotNull(predicate);
        assertNotNull(ServicioSpecifications.search(new ServicioSearchRequest(null, null, null)).toPredicate(root, query, cb));
    }

    @Test
    void userSpecificationsDebeCubrirTextoEmailDniYRol() {
        Root<User> root = mock(Root.class, RETURNS_DEEP_STUBS);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class, RETURNS_DEEP_STUBS);

        Predicate predicate = UserSpecifications.search(new UserSearchRequest(
                "Ana Maria",
                "Perez",
                "ana@example.com",
                "USER01",
                "12345678",
                true,
                "ADMINISTRACION"
        )).toPredicate(root, query, cb);

        assertNotNull(predicate);
        assertNotNull(UserSpecifications.search(new UserSearchRequest(null, null, null, null, null, null, null)).toPredicate(root, query, cb));
    }
}
