package com.pilli3800.inventario.service;

import com.pilli3800.inventario.data.dto.request.solicituditems.SolicitudItemsAprobarRequest;
import com.pilli3800.inventario.data.dto.request.solicituditems.SolicitudItemsCerrarSinDevolucionRequest;
import com.pilli3800.inventario.data.dto.request.solicituditems.SolicitudItemsCreateRequest;
import com.pilli3800.inventario.data.dto.request.solicituditems.SolicitudItemsDetalleRequest;
import com.pilli3800.inventario.data.dto.request.solicituditems.SolicitudItemsDevolverRequest;
import com.pilli3800.inventario.data.dto.request.solicituditems.SolicitudItemsEntregarRequest;
import com.pilli3800.inventario.data.dto.request.solicituditems.SolicitudItemsSearchRequest;
import com.pilli3800.inventario.data.dto.response.SolicitudItemsDashboardDto;
import com.pilli3800.inventario.data.dto.response.SolicitudItemsDto;
import com.pilli3800.inventario.data.models.Cuadrilla;
import com.pilli3800.inventario.data.models.InventarioServicio;
import com.pilli3800.inventario.data.models.Servicio;
import com.pilli3800.inventario.data.models.enums.EstadoSolicitudItems;
import com.pilli3800.inventario.data.models.item.Item;
import com.pilli3800.inventario.data.models.solicituditems.SolicitudItems;
import com.pilli3800.inventario.data.models.solicituditems.SolicitudItemsDetalle;
import com.pilli3800.inventario.data.models.user.Role;
import com.pilli3800.inventario.data.models.user.User;
import com.pilli3800.inventario.exception.ValidationException;
import com.pilli3800.inventario.repository.CuadrillaRepository;
import com.pilli3800.inventario.repository.InventarioServicioRepository;
import com.pilli3800.inventario.repository.ItemRepository;
import com.pilli3800.inventario.repository.MovimientoInventarioRepository;
import com.pilli3800.inventario.repository.SolicitudItemsRepository;
import com.pilli3800.inventario.repository.ServicioRepository;
import com.pilli3800.inventario.repository.UserRepository;
import com.pilli3800.inventario.validator.SolicitudItemsCreateValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SolicitudItemsServiceTest {

    @Mock
    private SolicitudItemsRepository solicitudItemsRepository;
    @Mock
    private SolicitudItemsCreateValidator createValidator;
    @Mock
    private UserService userService;
    @Mock
    private UserRepository userRepository;
    @Mock
    private CuadrillaRepository cuadrillaRepository;
    @Mock
    private ServicioRepository servicioRepository;
    @Mock
    private ItemRepository itemRepository;
    @Mock
    private InventarioServicioRepository inventarioServicioRepository;
    @Mock
    private MovimientoInventarioRepository movimientoInventarioRepository;
    @Mock
    private ValeSalidaService valeSalidaService;
    @Mock
    private ComprobanteDevolucionService comprobanteDevolucionService;

    @InjectMocks
    private SolicitudItemsService solicitudItemsService;

    private User usuario;
    private Servicio servicio;
    private Cuadrilla cuadrilla;
    private Item item;

    @BeforeEach
    void setUp() {
        usuario = new User();
        usuario.setId(1L);
        usuario.setIdentUsuario("USER01");
        usuario.setNombres("Juan");
        usuario.setApellidos("Perez");
        usuario.setDni("12345678");
        usuario.setEnabled(true);
        usuario.setRoles(Set.of(role("JEFE_CUADRILLA")));

        servicio = new Servicio();
        servicio.setId(1L);
        servicio.setCodigo("SERV01");
        servicio.setNombre("Servicio 1");
        servicio.setEnabled(true);

        cuadrilla = new Cuadrilla();
        cuadrilla.setId(1L);
        cuadrilla.setCodigoCuadrilla("CUAD01");
        cuadrilla.setJefeCuadrilla(usuario);
        cuadrilla.setServicio(servicio);
        cuadrilla.setEnabled(true);

        item = new Item();
        item.setId(1L);
        item.setCodigoItem("ITM001");
        item.setNombre("Item Uno");
        item.setEnabled(true);
    }

    @Test
    void debeListarSolicitudesConFiltroDeUsuario() {
        SolicitudItems solicitud = solicitudBase(EstadoSolicitudItems.PENDIENTE);
        Pageable pageable = PageRequest.of(0, 10);
        when(userRepository.findByIdentUsuario("USER01")).thenReturn(Optional.of(usuario));
        when(solicitudItemsRepository.findAll((Specification) any(), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(solicitud)));

        var page = solicitudItemsService.getSolicitudes(
                new SolicitudItemsSearchRequest(null, "USER01", null, null, null, null, null),
                pageable
        );

        assertEquals(1L, page.getTotalElements());
    }

    @Test
    void debeConstruirDashboard() {
        SolicitudItems pendiente = solicitudBase(EstadoSolicitudItems.PENDIENTE);
        SolicitudItems entregada = solicitudBase(EstadoSolicitudItems.ENTREGADO);
        entregada.setFechaEntrega(LocalDateTime.of(2025, 1, 10, 10, 0));

        when(userService.getUserRoles()).thenReturn(List.of("ROLE_ADMIN"));
        when(solicitudItemsRepository.buscarParaDashboard(any(), any(), any(), any(), any()))
                .thenReturn(List.of(pendiente, entregada));

        SolicitudItemsDashboardDto dashboard = solicitudItemsService.getDashboard(
                null,
                null,
                null,
                null,
                null,
                false
        );

        assertEquals(2L, dashboard.total());
        assertEquals(2L, dashboard.abiertas());
        assertEquals(0L, dashboard.finales());
        assertEquals(1L, dashboard.pendientes());
        assertEquals(1L, dashboard.entregadas());
        assertEquals(1, dashboard.pendientesCierre().size());
    }

    @Test
    void debeConstruirDashboardConRanking() {
        SolicitudItems pendiente = solicitudBase(EstadoSolicitudItems.PENDIENTE);
        when(userService.getUserRoles()).thenReturn(List.of("ROLE_ADMIN"));
        when(solicitudItemsRepository.buscarParaDashboard(any(), any(), any(), any(), any()))
                .thenReturn(List.of(pendiente));
        when(solicitudItemsRepository.buscarTopCuadrillasDashboard(any(), any(), any(), any(), any()))
                .thenReturn(List.of());

        SolicitudItemsDashboardDto dashboard = solicitudItemsService.getDashboard(
                null,
                null,
                "SERV01",
                "CUAD01",
                null,
                true
        );

        assertEquals(1L, dashboard.total());
        assertTrue(dashboard.topCuadrillas().isEmpty());
    }

    @Test
    void debeCrearSolicitud() {
        when(userService.getIdentUsuario()).thenReturn("USER01");
        when(userRepository.findByIdentUsuario("USER01")).thenReturn(Optional.of(usuario));
        when(solicitudItemsRepository.existsBySolicitanteAndEstadoIn(eq(usuario), anyList())).thenReturn(false);
        when(cuadrillaRepository.findByCodigoCuadrilla("CUAD01")).thenReturn(Optional.of(cuadrilla));
        when(servicioRepository.findByCodigo("SERV01")).thenReturn(Optional.of(servicio));
        when(itemRepository.findByCodigoItem("ITM001")).thenReturn(Optional.of(item));
        when(solicitudItemsRepository.save(any(SolicitudItems.class))).thenAnswer(invocation -> {
            SolicitudItems solicitud = invocation.getArgument(0);
            solicitud.setId(10L);
            solicitud.setFcCreacion(LocalDateTime.of(2025, 1, 10, 10, 0));
            return solicitud;
        });

        SolicitudItemsDto dto = solicitudItemsService.crearSolicitud(new SolicitudItemsCreateRequest(
                "CUAD01",
                "SERV01",
                "Obs",
                List.of(new SolicitudItemsDetalleRequest("ITM001", 2L))
        ));

        assertEquals(EstadoSolicitudItems.PENDIENTE, dto.estado());
        assertEquals(1, dto.detalles().size());
    }

    @Test
    void debeRechazarCrearSolicitudSiYaTieneActiva() {
        when(userService.getIdentUsuario()).thenReturn("USER01");
        when(userRepository.findByIdentUsuario("USER01")).thenReturn(Optional.of(usuario));
        when(solicitudItemsRepository.existsBySolicitanteAndEstadoIn(eq(usuario), anyList())).thenReturn(true);

        assertThrows(ValidationException.class, () -> solicitudItemsService.crearSolicitud(new SolicitudItemsCreateRequest(
                "CUAD01",
                "SERV01",
                null,
                List.of(new SolicitudItemsDetalleRequest("ITM001", 2L))
        )));
    }

    @Test
    void debeAprobarSolicitud() {
        SolicitudItems solicitud = solicitudBase(EstadoSolicitudItems.PENDIENTE);
        solicitud.setId(10L);
        SolicitudItemsDetalle detalle = solicitud.getDetalles().get(0);
        InventarioServicio inventarioServicio = inventarioServicio(5L);

        when(solicitudItemsRepository.findById(10L)).thenReturn(Optional.of(solicitud));
        when(userService.getIdentUsuario()).thenReturn("USER01");
        when(userRepository.findByIdentUsuario("USER01")).thenReturn(Optional.of(usuario));
        when(inventarioServicioRepository.findByServicioIdAndItemId(1L, 1L)).thenReturn(Optional.of(inventarioServicio));
        when(solicitudItemsRepository.save(any(SolicitudItems.class))).thenAnswer(invocation -> invocation.getArgument(0));

        solicitudItemsService.aprobarSolicitud(10L, new SolicitudItemsAprobarRequest("ok"));

        assertEquals(3L, inventarioServicio.getStockActual());
        assertEquals(EstadoSolicitudItems.APROBADA, solicitud.getEstado());
        assertNotNull(solicitud.getFechaAprobacion());
        verifyNoInteractions(valeSalidaService);
    }

    @Test
    void debeRechazarAprobacionSiNoEstaPendiente() {
        SolicitudItems solicitud = solicitudBase(EstadoSolicitudItems.APROBADA);
        solicitud.setId(10L);
        when(solicitudItemsRepository.findById(10L)).thenReturn(Optional.of(solicitud));

        assertThrows(ValidationException.class, () ->
                solicitudItemsService.aprobarSolicitud(10L, new SolicitudItemsAprobarRequest("ok")));
    }

    @Test
    void debeEntregarSolicitud() {
        SolicitudItems solicitud = solicitudBase(EstadoSolicitudItems.APROBADA);
        solicitud.setId(10L);
        when(solicitudItemsRepository.findById(10L)).thenReturn(Optional.of(solicitud));
        when(userService.getIdentUsuario()).thenReturn("USER01");
        when(userRepository.findByIdentUsuario("USER01")).thenReturn(Optional.of(usuario));
        when(solicitudItemsRepository.save(any(SolicitudItems.class))).thenAnswer(invocation -> invocation.getArgument(0));

        solicitudItemsService.entregarSolicitud(10L, new SolicitudItemsEntregarRequest("entregado"));

        assertEquals(EstadoSolicitudItems.ENTREGADO, solicitud.getEstado());
        verify(valeSalidaService).generarValeSiNoExiste(solicitud);
    }

    @Test
    void debeDevolverSolicitud() {
        SolicitudItems solicitud = solicitudBase(EstadoSolicitudItems.ENTREGADO);
        solicitud.setId(10L);
        solicitud.setFechaEntrega(LocalDateTime.of(2025, 1, 10, 10, 0));
        when(solicitudItemsRepository.findById(10L)).thenReturn(Optional.of(solicitud));
        when(userService.getIdentUsuario()).thenReturn("USER01");
        when(userRepository.findByIdentUsuario("USER01")).thenReturn(Optional.of(usuario));
        when(movimientoInventarioRepository.sumarCantidadDevueltaPorSolicitudEItem(10L, item)).thenReturn(0L);
        when(inventarioServicioRepository.findByServicioIdAndItemId(1L, 1L))
                .thenReturn(Optional.of(inventarioServicio(0L)));
        when(solicitudItemsRepository.save(any(SolicitudItems.class))).thenAnswer(invocation -> invocation.getArgument(0));

        SolicitudItemsDto dto = solicitudItemsService.devolverSolicitud(10L, new SolicitudItemsDevolverRequest(
                "devolucion",
                List.of(new SolicitudItemsDetalleRequest("ITM001", 1L))
        ));

        assertEquals(EstadoSolicitudItems.DEVUELTA, dto.estado());
        verify(comprobanteDevolucionService).generarComprobanteSiNoExiste(solicitud);
    }

    @Test
    void debeRechazarDevolucionSiHayItemsDuplicados() {
        SolicitudItems solicitud = solicitudBase(EstadoSolicitudItems.ENTREGADO);
        solicitud.setId(10L);
        when(solicitudItemsRepository.findById(10L)).thenReturn(Optional.of(solicitud));
        when(userService.getIdentUsuario()).thenReturn("USER01");
        when(userRepository.findByIdentUsuario("USER01")).thenReturn(Optional.of(usuario));

        assertThrows(ValidationException.class, () -> solicitudItemsService.devolverSolicitud(10L, new SolicitudItemsDevolverRequest(
                "devolucion",
                List.of(
                        new SolicitudItemsDetalleRequest("ITM001", 1L),
                        new SolicitudItemsDetalleRequest("ITM001", 1L)
                )
        )));
    }

    @Test
    void debeCerrarSinDevolucion() {
        SolicitudItems solicitud = solicitudBase(EstadoSolicitudItems.ENTREGADO);
        solicitud.setId(10L);
        when(solicitudItemsRepository.findById(10L)).thenReturn(Optional.of(solicitud));
        when(userService.getIdentUsuario()).thenReturn("USER01");
        when(userRepository.findByIdentUsuario("USER01")).thenReturn(Optional.of(usuario));
        when(solicitudItemsRepository.save(any(SolicitudItems.class))).thenAnswer(invocation -> invocation.getArgument(0));

        SolicitudItemsDto dto = solicitudItemsService.cerrarSinDevolucion(10L, new SolicitudItemsCerrarSinDevolucionRequest("sin devolucion"));

        assertEquals(EstadoSolicitudItems.CERRADA_SIN_DEVOLUCION, dto.estado());
    }

    private SolicitudItems solicitudBase(EstadoSolicitudItems estado) {
        SolicitudItems solicitud = new SolicitudItems();
        solicitud.setCuadrilla(cuadrilla);
        solicitud.setSolicitante(usuario);
        solicitud.setServicioOrigen(servicio);
        solicitud.setEstado(estado);
        solicitud.setObservaciones("Obs");
        solicitud.setFcCreacion(LocalDateTime.of(2025, 1, 10, 8, 0));

        SolicitudItemsDetalle detalle = new SolicitudItemsDetalle();
        detalle.setSolicitud(solicitud);
        detalle.setItem(item);
        detalle.setCantidad(2L);
        solicitud.getDetalles().add(detalle);

        return solicitud;
    }

    private InventarioServicio inventarioServicio(long stock) {
        InventarioServicio inventarioServicio = new InventarioServicio();
        inventarioServicio.setServicio(servicio);
        inventarioServicio.setItem(item);
        inventarioServicio.setStockActual(stock);
        return inventarioServicio;
    }

    private Role role(String nombre) {
        Role role = new Role();
        role.setNombreRol(nombre);
        return role;
    }
}
