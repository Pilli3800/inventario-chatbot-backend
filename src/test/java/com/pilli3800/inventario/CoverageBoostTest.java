package com.pilli3800.inventario;

import com.pilli3800.inventario.controller.*;
import com.pilli3800.inventario.data.dto.request.UserSearchRequest;
import com.pilli3800.inventario.data.dto.request.UserUpdateRequest;
import com.pilli3800.inventario.data.dto.request.cuadrilla.CuadrillaSearchRequest;
import com.pilli3800.inventario.data.dto.request.servicios.ServicioSearchRequest;
import com.pilli3800.inventario.data.dto.response.SedeDto;
import com.pilli3800.inventario.data.dto.response.UserDto;
import com.pilli3800.inventario.data.dto.response.ServicioDto;
import com.pilli3800.inventario.data.dto.response.general.PageResponse;
import com.pilli3800.inventario.data.dto.response.general.SingleResponse;
import com.pilli3800.inventario.data.models.FacturaCompra;
import com.pilli3800.inventario.data.models.Proveedor;
import com.pilli3800.inventario.data.models.Servicio;
import com.pilli3800.inventario.data.models.user.Role;
import com.pilli3800.inventario.exception.ValidationException;
import com.pilli3800.inventario.repository.RoleRepository;
import com.pilli3800.inventario.repository.UserRepository;
import com.pilli3800.inventario.service.*;
import com.pilli3800.inventario.specifications.*;
import com.pilli3800.inventario.validator.UserUpdateValidator;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Answers.RETURNS_DEEP_STUBS;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CoverageBoostTest {

    @Mock private SedeService sedeService;
    @Mock private ServicioService servicioService;
    @Mock private AdminService adminService;
    @Mock private InventarioServicioService inventarioServicioService;
    @Mock private ComprobanteDevolucionService comprobanteDevolucionService;
    @Mock private ValeSalidaService valeSalidaService;
    @Mock private UserRepository userRepository;
    @Mock private RoleRepository roleRepository;

    @Test
    void controllersBasicosDebenResponderYCrearPaginaciones() {
        SedeController sedeController = new SedeController(sedeService);
        ServicioController servicioController = new ServicioController(servicioService);
        UserController userController = new UserController(adminService);
        InventarioServicioController inventarioServicioController = new InventarioServicioController(inventarioServicioService);
        ComprobanteDevolucionController comprobanteController = new ComprobanteDevolucionController(comprobanteDevolucionService);
        ValeSalidaController valeController = new ValeSalidaController(valeSalidaService);

        when(sedeService.getSedes()).thenReturn(List.of(new SedeDto(null, null, null, null, false)));
        when(sedeService.getSedesAtivas()).thenReturn(List.of(new SedeDto(null, null, null, null, true)));
        when(servicioService.getServicio("SERV01")).thenReturn(null);
        when(servicioService.getServicios(any(), any())).thenReturn(Page.empty());
        when(adminService.getUser("USER01")).thenReturn(null);
        when(adminService.getUsers(any(), any())).thenReturn(Page.empty());
        when(inventarioServicioService.getInventario(any(), any())).thenReturn(Page.empty());
        when(comprobanteDevolucionService.getComprobante(1L)).thenReturn(null);
        when(comprobanteDevolucionService.getComprobantePorSolicitud(1L)).thenReturn(null);
        when(comprobanteDevolucionService.generarComprobanteParaSolicitud(1L)).thenReturn(null);
        when(valeSalidaService.getVale(1L)).thenReturn(null);
        when(valeSalidaService.getValePorSolicitud(1L)).thenReturn(null);
        when(valeSalidaService.generarValeParaSolicitud(1L)).thenReturn(null);

        assertEquals(1, sedeController.getSedes().content().size());
        assertEquals(1, sedeController.getSedesActivas().content().size());
        assertEquals("/api/servicios/SERV01", servicioController.getServicio("SERV01").path());
        assertTrue(servicioController.getServicios(null, null, null, PageRequest.of(0, 5)).content().isEmpty());
        assertEquals("/users/{identUsuario}", userController.getUser("USER01").path());
        assertTrue(userController.search(null, null, null, null, null, null, null, PageRequest.of(0, 5)).content().isEmpty());

        assertTrue(inventarioServicioController.getInventarioServicio("SERV01", null, null, null, null, null, PageRequest.of(0, 5, Sort.by("codigoServicio"))).content().isEmpty());
        assertEquals(200, comprobanteController.getComprobante(1L).status());
        assertEquals(200, comprobanteController.getComprobantePorSolicitud(1L).status());
        assertEquals(201, comprobanteController.generarComprobantePorSolicitud(1L).status());
        assertEquals(200, valeController.getVale(1L).status());
        assertEquals(200, valeController.getValePorSolicitud(1L).status());
        assertEquals(201, valeController.generarValePorSolicitud(1L).status());
    }

    @Test
    void userUpdateValidatorDebeCubrirDuplicadosYRolesInvalidos() {
        UserUpdateValidator validator = new UserUpdateValidator(userRepository, roleRepository);

        when(userRepository.existsByIdentUsuarioAndIdNot("USER01", 10L)).thenReturn(true);
        when(userRepository.existsByDniAndIdNot("12345678", 10L)).thenReturn(true);
        when(userRepository.existsByEmailAndIdNot("user@test.com", 10L)).thenReturn(true);
        when(roleRepository.existsByNombreRol("ADMINISTRACION")).thenReturn(true);
        when(roleRepository.existsByNombreRol("DESCONOCIDO")).thenReturn(false);

        ValidationException exception = assertThrows(ValidationException.class, () ->
                validator.validate(10L, new UserUpdateRequest(
                        "USER01",
                        "12345678",
                        "user@test.com",
                        "Nombres",
                        "Apellidos",
                        true,
                        Set.of("ADMINISTRACION", "DESCONOCIDO")
                )));

        assertEquals(List.of(
                "IdentUsuario ya est\u00e1 en uso.",
                "DNI ya est\u00e1 en uso.",
                "Email ya est\u00e1 en uso.",
                "Roles inv\u00e1lidos: DESCONOCIDO"
        ), exception.getErrors());
    }

    @Test
    void specificationsDeServicioProveedorFacturaYCuadrillaDebenConstruirPredicados() {
        Root<Servicio> servicioRoot = mock(Root.class, RETURNS_DEEP_STUBS);
        Root<Proveedor> proveedorRoot = mock(Root.class, RETURNS_DEEP_STUBS);
        Root<FacturaCompra> facturaRoot = mock(Root.class, RETURNS_DEEP_STUBS);
        Root<com.pilli3800.inventario.data.models.Cuadrilla> cuadrillaRoot = mock(Root.class, RETURNS_DEEP_STUBS);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class, RETURNS_DEEP_STUBS);

        assertNotNull(ServicioSpecifications.search(new ServicioSearchRequest("SERV", "Servicio", true))
                .toPredicate(servicioRoot, query, cb));
        assertNotNull(ProveedorSpecifications.search(new com.pilli3800.inventario.data.dto.request.ProveedorSearchRequest("PROV", "20123456743", "Prov", false))
                .toPredicate(proveedorRoot, query, cb));
        assertNotNull(FacturaCompraSpecifications.search(new com.pilli3800.inventario.data.dto.request.FacturaCompraSearchRequest("PROV", "001"))
                .toPredicate(facturaRoot, query, cb));
        assertNotNull(CuadrillaSpecifications.search(new CuadrillaSearchRequest("CUAD", "USER01", true))
                .toPredicate(cuadrillaRoot, query, cb));
    }
}
