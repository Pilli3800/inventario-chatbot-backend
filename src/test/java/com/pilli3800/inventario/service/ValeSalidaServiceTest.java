package com.pilli3800.inventario.service;

import com.pilli3800.inventario.data.dto.response.ValeSalidaDto;
import com.pilli3800.inventario.data.models.Sede;
import com.pilli3800.inventario.data.models.Servicio;
import com.pilli3800.inventario.data.models.enums.EstadoSolicitudItems;
import com.pilli3800.inventario.data.models.item.Item;
import com.pilli3800.inventario.data.models.solicituditems.SolicitudItems;
import com.pilli3800.inventario.data.models.solicituditems.SolicitudItemsDetalle;
import com.pilli3800.inventario.data.models.user.Role;
import com.pilli3800.inventario.data.models.user.User;
import com.pilli3800.inventario.data.models.valesalida.ValeSalida;
import com.pilli3800.inventario.repository.SolicitudItemsRepository;
import com.pilli3800.inventario.repository.ValeSalidaRepository;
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
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ValeSalidaServiceTest {

    @Mock
    private ValeSalidaRepository valeSalidaRepository;
    @Mock
    private SolicitudItemsRepository solicitudItemsRepository;

    @InjectMocks
    private ValeSalidaService valeSalidaService;

    private SolicitudItems solicitud;
    private Item item;

    @BeforeEach
    void setUp() {
        User solicitante = user("USER01");
        User jefe = user("USER02");
        Servicio servicio = servicio();
        Sede sede = sede();

        item = new Item();
        item.setId(1L);
        item.setCodigoItem("ITM001");
        item.setNombre("Item Uno");
        item.setDescripcion("Desc");

        solicitud = new SolicitudItems();
        solicitud.setId(10L);
        solicitud.setEstado(EstadoSolicitudItems.ENTREGADO);
        solicitud.setSolicitante(solicitante);
        solicitud.setUsuarioEntrega(solicitante);
        solicitud.setFechaEntrega(LocalDateTime.of(2025, 1, 10, 10, 0));
        solicitud.setFechaAprobacion(LocalDateTime.of(2025, 1, 9, 10, 0));
        solicitud.setFcCreacion(LocalDateTime.of(2025, 1, 8, 10, 0));
        solicitud.setObservacionesEntrega("Obs entrega");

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
    void debeGenerarValeParaSolicitud() {
        ValeSalida vale = valeBase();
        when(solicitudItemsRepository.findById(10L)).thenReturn(Optional.of(solicitud));
        when(valeSalidaRepository.existsBySolicitudId(10L)).thenReturn(false);
        when(valeSalidaRepository.save(any(ValeSalida.class))).thenAnswer(invocation -> {
            ValeSalida value = invocation.getArgument(0);
            value.setId(1L);
            return value;
        });
        when(valeSalidaRepository.findById(1L)).thenReturn(Optional.of(vale));

        ValeSalidaDto dto = valeSalidaService.generarValeParaSolicitud(10L);

        assertEquals("VS-000001", dto.numeroVale());
        assertEquals(1, dto.detalles().size());
    }

    @Test
    void debeGenerarPdfDeVale() {
        ValeSalida vale = valeBase();
        vale.setId(1L);
        when(valeSalidaRepository.findById(1L)).thenReturn(Optional.of(vale));

        byte[] pdf = valeSalidaService.generarPdfVale(1L);

        assertEquals(true, pdf.length > 0);
    }

    @Test
    void debeFallarSiLaSolicitudNoEstaEntregada() {
        solicitud.setEstado(EstadoSolicitudItems.APROBADA);
        when(solicitudItemsRepository.findById(10L)).thenReturn(Optional.of(solicitud));
        when(valeSalidaRepository.existsBySolicitudId(10L)).thenReturn(false);

        assertThrows(RuntimeException.class, () -> valeSalidaService.generarValeParaSolicitud(10L));
    }

    private ValeSalida valeBase() {
        ValeSalida vale = new ValeSalida();
        vale.setSolicitud(solicitud);
        vale.setFechaGeneracion(LocalDateTime.of(2025, 1, 10, 10, 0));
        vale.setNumeroVale("VS-000001");
        com.pilli3800.inventario.data.models.valesalida.ValeSalidaDetalle detalle =
                new com.pilli3800.inventario.data.models.valesalida.ValeSalidaDetalle();
        detalle.setValeSalida(vale);
        detalle.setItem(item);
        detalle.setNumeroItem(1);
        detalle.setCantidadEntregada(2L);
        detalle.setCodigoItemSnapshot(item.getCodigoItem());
        detalle.setNombreItemSnapshot(item.getNombre());
        detalle.setDescripcionItemSnapshot(item.getDescripcion());
        vale.getDetalles().add(detalle);
        return vale;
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

    private Sede sede() {
        Sede sede = new Sede();
        sede.setId(1L);
        sede.setCodigo("SE");
        sede.setNombre("Sede 1");
        return sede;
    }
}
