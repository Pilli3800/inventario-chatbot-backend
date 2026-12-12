package com.pilli3800.inventario.service;

import com.pilli3800.inventario.data.dto.response.ComprobanteDevolucionDto;
import com.pilli3800.inventario.data.models.Sede;
import com.pilli3800.inventario.data.models.Servicio;
import com.pilli3800.inventario.data.models.comprobantedevolucion.ComprobanteDevolucion;
import com.pilli3800.inventario.data.models.comprobantedevolucion.ComprobanteDevolucionDetalle;
import com.pilli3800.inventario.data.models.enums.EstadoSolicitudItems;
import com.pilli3800.inventario.data.models.enums.TipoMovimiento;
import com.pilli3800.inventario.data.models.item.Item;
import com.pilli3800.inventario.data.models.solicituditems.SolicitudItems;
import com.pilli3800.inventario.data.models.solicituditems.SolicitudItemsDetalle;
import com.pilli3800.inventario.data.models.user.Role;
import com.pilli3800.inventario.data.models.user.User;
import com.pilli3800.inventario.data.models.valesalida.ValeSalida;
import com.pilli3800.inventario.repository.ComprobanteDevolucionRepository;
import com.pilli3800.inventario.repository.MovimientoInventarioRepository;
import com.pilli3800.inventario.repository.SolicitudItemsRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ComprobanteDevolucionServiceTest {

    @Mock
    private ComprobanteDevolucionRepository comprobanteDevolucionRepository;
    @Mock
    private SolicitudItemsRepository solicitudItemsRepository;
    @Mock
    private MovimientoInventarioRepository movimientoInventarioRepository;

    @InjectMocks
    private ComprobanteDevolucionService comprobanteDevolucionService;

    private SolicitudItems solicitud;
    private Item item;

    @BeforeEach
    void setUp() {
        User devolucion = user("USER01");
        User jefe = user("USER02");
        Servicio servicio = servicio();

        item = new Item();
        item.setId(1L);
        item.setCodigoItem("ITM001");
        item.setNombre("Item Uno");
        item.setDescripcion("Desc");

        solicitud = new SolicitudItems();
        solicitud.setId(10L);
        solicitud.setEstado(EstadoSolicitudItems.DEVUELTA);
        solicitud.setUsuarioDevolucion(devolucion);
        solicitud.setFechaDevolucion(LocalDateTime.of(2025, 1, 10, 10, 0));
        solicitud.setObservacionesDevolucion("Obs devolucion");

        com.pilli3800.inventario.data.models.Cuadrilla cuadrilla = new com.pilli3800.inventario.data.models.Cuadrilla();
        cuadrilla.setCodigoCuadrilla("CUAD01");
        cuadrilla.setJefeCuadrilla(jefe);
        cuadrilla.setServicio(servicio);
        solicitud.setCuadrilla(cuadrilla);

        SolicitudItemsDetalle detalle = new SolicitudItemsDetalle();
        detalle.setSolicitud(solicitud);
        detalle.setItem(item);
        detalle.setCantidad(2L);
        solicitud.getDetalles().add(detalle);
    }

    @Test
    void debeGenerarComprobanteParaSolicitud() {
        ComprobanteDevolucion comprobante = comprobanteBase();
        when(solicitudItemsRepository.findById(10L)).thenReturn(Optional.of(solicitud));
        when(comprobanteDevolucionRepository.existsBySolicitudId(10L)).thenReturn(false);
        when(movimientoInventarioRepository.findBySolicitudIdAndTipoMovimientoOrderByIdAsc(10L, TipoMovimiento.DEVOLUCION))
                .thenReturn(List.of(movimiento()));
        when(comprobanteDevolucionRepository.save(any(ComprobanteDevolucion.class))).thenAnswer(invocation -> {
            ComprobanteDevolucion value = invocation.getArgument(0);
            value.setId(1L);
            return value;
        });
        when(comprobanteDevolucionRepository.findById(1L)).thenReturn(Optional.of(comprobante));

        ComprobanteDevolucionDto dto = comprobanteDevolucionService.generarComprobanteParaSolicitud(10L);

        assertEquals("CD-000001", dto.numeroComprobante());
        assertEquals(1, dto.detalles().size());
    }

    @Test
    void debeObtenerComprobantePorSolicitud() {
        ComprobanteDevolucion comprobante = comprobanteBase();
        comprobante.setId(1L);
        when(comprobanteDevolucionRepository.findBySolicitudId(10L)).thenReturn(Optional.of(comprobante));

        ComprobanteDevolucionDto dto = comprobanteDevolucionService.getComprobantePorSolicitud(10L);

        assertEquals("CD-000001", dto.numeroComprobante());
        assertEquals(1, dto.detalles().size());
    }

    @Test
    void debeFallarSiLaSolicitudNoEstaDevuelta() {
        solicitud.setEstado(EstadoSolicitudItems.APROBADA);
        when(solicitudItemsRepository.findById(10L)).thenReturn(Optional.of(solicitud));
        when(comprobanteDevolucionRepository.existsBySolicitudId(10L)).thenReturn(false);

        assertThrows(RuntimeException.class, () -> comprobanteDevolucionService.generarComprobanteParaSolicitud(10L));
    }

    private ComprobanteDevolucion comprobanteBase() {
        ComprobanteDevolucion comprobante = new ComprobanteDevolucion();
        comprobante.setSolicitud(solicitud);
        comprobante.setFechaGeneracion(LocalDateTime.of(2025, 1, 10, 10, 0));
        comprobante.setNumeroComprobante("CD-000001");
        ComprobanteDevolucionDetalle detalle = new ComprobanteDevolucionDetalle();
        detalle.setComprobanteDevolucion(comprobante);
        detalle.setItem(item);
        detalle.setNumeroItem(1);
        detalle.setCantidadDevuelta(2L);
        detalle.setCodigoItemSnapshot(item.getCodigoItem());
        detalle.setNombreItemSnapshot(item.getNombre());
        detalle.setDescripcionItemSnapshot(item.getDescripcion());
        comprobante.getDetalles().add(detalle);
        return comprobante;
    }

    private com.pilli3800.inventario.data.models.MovimientoInventario movimiento() {
        com.pilli3800.inventario.data.models.MovimientoInventario movimiento = new com.pilli3800.inventario.data.models.MovimientoInventario();
        movimiento.setId(1L);
        movimiento.setTipoMovimiento(TipoMovimiento.DEVOLUCION);
        movimiento.setCantidad(2L);
        movimiento.setInventarioServicioDestino(inventarioServicio());
        return movimiento;
    }

    private com.pilli3800.inventario.data.models.InventarioServicio inventarioServicio() {
        com.pilli3800.inventario.data.models.InventarioServicio inventarioServicio = new com.pilli3800.inventario.data.models.InventarioServicio();
        inventarioServicio.setItem(item);
        inventarioServicio.setServicio(servicio());
        inventarioServicio.setStockActual(0L);
        return inventarioServicio;
    }

    private User user(String identUsuario) {
        User user = new User();
        user.setId("USER02".equals(identUsuario) ? 2L : 1L);
        user.setIdentUsuario(identUsuario);
        user.setNombres("Nombre");
        user.setApellidos("Apellido");
        user.setDni("12345678");
        user.setRoles(Set.of(role("JEFE_CUADRILLA")));
        return user;
    }

    private Role role(String nombre) {
        Role role = new Role();
        role.setNombreRol(nombre);
        return role;
    }

    private Servicio servicio() {
        Servicio servicio = new Servicio();
        servicio.setId(1L);
        servicio.setCodigo("SERV01");
        servicio.setNombre("Servicio 1");
        return servicio;
    }
}
