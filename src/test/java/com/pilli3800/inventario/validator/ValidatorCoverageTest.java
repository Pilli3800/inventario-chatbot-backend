package com.pilli3800.inventario.validator;

import com.pilli3800.inventario.data.dto.request.*;
import com.pilli3800.inventario.data.dto.request.conteofisico.ConteoFisicoCreateRequest;
import com.pilli3800.inventario.data.dto.request.conteofisico.ConteoFisicoDetalleRequest;
import com.pilli3800.inventario.data.dto.request.cuadrilla.CuadrillaCreateRequest;
import com.pilli3800.inventario.data.dto.request.movimientos.MovimientoCompraCreateRequest;
import com.pilli3800.inventario.data.dto.request.solicituditems.SolicitudItemsCreateRequest;
import com.pilli3800.inventario.data.dto.request.solicituditems.SolicitudItemsDetalleRequest;
import com.pilli3800.inventario.data.models.Cuadrilla;
import com.pilli3800.inventario.data.models.InventarioSede;
import com.pilli3800.inventario.data.models.InventarioServicio;
import com.pilli3800.inventario.data.models.Proveedor;
import com.pilli3800.inventario.data.models.Sede;
import com.pilli3800.inventario.data.models.Servicio;
import com.pilli3800.inventario.data.models.enums.TipoInventarioConteo;
import com.pilli3800.inventario.data.models.enums.TipoItem;
import com.pilli3800.inventario.data.models.item.Item;
import com.pilli3800.inventario.data.models.user.Role;
import com.pilli3800.inventario.data.models.user.User;
import com.pilli3800.inventario.exception.ValidationException;
import com.pilli3800.inventario.repository.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ValidatorCoverageTest {

    @Mock private CuadrillaRepository cuadrillaRepository;
    @Mock private UserRepository userRepository;
    @Mock private ServicioRepository servicioRepository;
    @Mock private ItemRepository itemRepository;
    @Mock private SedeRepository sedeRepository;
    @Mock private InventarioSedeRepository inventarioSedeRepository;
    @Mock private InventarioServicioRepository inventarioServicioRepository;
    @Mock private MovimientoInventarioRepository movimientoInventarioRepository;
    @Mock private ProveedorRepository proveedorRepository;
    @Mock private FacturaCompraRepository facturaCompraRepository;

    @InjectMocks private CuadrillaValidator cuadrillaValidator;
    @InjectMocks private CuadrillaUpdateValidator cuadrillaUpdateValidator;
    @InjectMocks private InventarioSedeValidator inventarioSedeValidator;
    @InjectMocks private InventarioServicioValidator inventarioServicioValidator;
    @InjectMocks private InventarioSedeDeleteValidator inventarioSedeDeleteValidator;
    @InjectMocks private InventarioServicioDeleteValidator inventarioServicioDeleteValidator;
    @InjectMocks private ProveedorUpdateValidator proveedorUpdateValidator;
    @InjectMocks private ServicioUpdateValidator servicioUpdateValidator;
    @InjectMocks private ItemUpdateValidator itemUpdateValidator;
    @InjectMocks private MovimientoCompraCreateValidator movimientoCompraCreateValidator;
    @InjectMocks private FacturaCompraValidator facturaCompraValidator;
    @InjectMocks private SolicitudItemsCreateValidator solicitudItemsCreateValidator;
    @InjectMocks private ConteoFisicoCreateValidator conteoFisicoCreateValidator;

    @AfterEach
    void limpiarContexto() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void cuadrillaValidatorDebeAceptarCasoValidoYRechazarErroresPrincipales() {
        when(cuadrillaRepository.existsByCodigoCuadrilla("CUAD01")).thenReturn(false);
        when(userRepository.findByIdentUsuario("USER01")).thenReturn(Optional.of(usuario("USER01", true, true)));
        when(servicioRepository.existsByCodigo("SERV01")).thenReturn(true);

        assertDoesNotThrow(() -> cuadrillaValidator.validate(
                new CuadrillaCreateRequest("CUAD01", "USER01", "SERV01")
        ));

        when(cuadrillaRepository.existsByCodigoCuadrilla("CUAD01")).thenReturn(true);
        when(userRepository.findByIdentUsuario("USER01")).thenReturn(Optional.of(usuario("USER01", false, false)));
        when(servicioRepository.existsByCodigo("SERV01")).thenReturn(false);

        ValidationException exception = assertThrows(ValidationException.class, () ->
                cuadrillaValidator.validate(new CuadrillaCreateRequest("CUAD01", "USER01", "SERV01")));

        assertEquals(List.of(
                "El c\u00f3digo de la cuadrilla ya existe",
                "El usuario no tiene el rol JEFE_CUADRILLA",
                "El usuario est\u00e1 deshabilitado",
                "El servicio no existe"
        ), exception.getErrors());
    }

    @Test
    void cuadrillaUpdateValidatorDebeCubrirFlujoCompleto() {
        when(cuadrillaRepository.findByCodigoCuadrilla("CUAD01")).thenReturn(Optional.of(cuadrilla(false, false)));

        ValidationException exception = assertThrows(ValidationException.class, () ->
                cuadrillaUpdateValidator.validate(
                        "CUAD01",
                        new com.pilli3800.inventario.data.dto.request.cuadrilla.CuadrillaUpdateRequest(
                                "USER01", "SERV01", true
                        )
                ));

        assertEquals(List.of(
                "El usuario no existe",
                "El servicio no existe",
                "No se puede activar la cuadrilla porque el jefe de cuadrilla est\u00e1 deshabilitado"
        ), exception.getErrors());

        when(cuadrillaRepository.findByCodigoCuadrilla("CUAD02")).thenReturn(Optional.of(cuadrilla(true, true)));
        when(userRepository.findByIdentUsuario("USER01")).thenReturn(Optional.of(usuario("USER01", true, true)));
        when(servicioRepository.findByCodigo("SERV01")).thenReturn(Optional.of(servicio(true)));

        assertDoesNotThrow(() -> cuadrillaUpdateValidator.validate(
                "CUAD02",
                new com.pilli3800.inventario.data.dto.request.cuadrilla.CuadrillaUpdateRequest(
                        "USER01", "SERV01", null
                )
        ));
    }

    @Test
    void inventarioSedeValidatorDebeCubrirErroresYCasoValido() {
        Item item = item(true);
        Sede sede = sede(true);
        when(itemRepository.findByCodigoItem("ITM01")).thenReturn(Optional.of(item));
        when(sedeRepository.findByCodigo("SE01")).thenReturn(Optional.of(sede));
        when(inventarioSedeRepository.existsByItemAndSede(item, sede)).thenReturn(false);

        assertDoesNotThrow(() -> inventarioSedeValidator.validate(
                new InventarioSedeCreateRequest(" it m01 ", "SE01")
        ));

        Item itemDesactivado = item(false);
        Sede sedeDesactivada = sede(false);
        when(itemRepository.findByCodigoItem("ITM01")).thenReturn(Optional.of(itemDesactivado));
        when(sedeRepository.findByCodigo("SE01")).thenReturn(Optional.of(sedeDesactivada));
        when(inventarioSedeRepository.existsByItemAndSede(itemDesactivado, sedeDesactivada)).thenReturn(true);

        ValidationException exception = assertThrows(ValidationException.class, () ->
                inventarioSedeValidator.validate(new InventarioSedeCreateRequest("ITM01", "SE01")));

        assertEquals(List.of(
                "El item est\u00e1 desactivado",
                "La sede est\u00e1 desactivada",
                "El item ya est\u00e1 asignado a esta sede"
        ), exception.getErrors());
    }

    @Test
    void inventarioServicioValidatorDebeCubrirErroresYCasoValido() {
        Item item = item(true);
        Servicio servicio = servicio(true);
        when(itemRepository.findByCodigoItem("ITM01")).thenReturn(Optional.of(item));
        when(servicioRepository.findByCodigo("SERV01")).thenReturn(Optional.of(servicio));
        when(inventarioServicioRepository.existsByItemAndServicio(item, servicio)).thenReturn(false);

        assertDoesNotThrow(() -> inventarioServicioValidator.validate(
                new InventarioServicioCreateRequest("ITM01", "SERV01")
        ));

        Item itemDesactivado = item(false);
        Servicio servicioDesactivado = servicio(false);
        when(itemRepository.findByCodigoItem("ITM01")).thenReturn(Optional.of(itemDesactivado));
        when(servicioRepository.findByCodigo("SERV01")).thenReturn(Optional.of(servicioDesactivado));
        when(inventarioServicioRepository.existsByItemAndServicio(itemDesactivado, servicioDesactivado)).thenReturn(true);

        ValidationException exception = assertThrows(ValidationException.class, () ->
                inventarioServicioValidator.validate(new InventarioServicioCreateRequest("ITM01", "SERV01")));

        assertEquals(List.of(
                "El item esta desactivado",
                "El servicio esta desactivado",
                "El item ya esta asignado a este servicio"
        ), exception.getErrors());
    }

    @Test
    void validadoresDeEliminacionDebenCubrirAmbosEscenarios() {
        InventarioSede inventarioSede = inventarioSede(0L);
        when(movimientoInventarioRepository.existsByInventarioOrigen(inventarioSede)).thenReturn(false);
        when(movimientoInventarioRepository.existsByInventarioDestino(inventarioSede)).thenReturn(false);
        assertDoesNotThrow(() -> inventarioSedeDeleteValidator.validate(inventarioSede));

        InventarioSede inventarioSedeConStock = inventarioSede(3L);
        when(movimientoInventarioRepository.existsByInventarioOrigen(inventarioSedeConStock)).thenReturn(true);
        ValidationException sedeException = assertThrows(ValidationException.class, () ->
                inventarioSedeDeleteValidator.validate(inventarioSedeConStock));
        assertEquals(List.of(
                "No se puede eliminar la asignaci\u00f3n porque el stock es mayor a cero",
                "No se puede eliminar la asignaci\u00f3n porque existen movimientos de inventario asociados"
        ), sedeException.getErrors());

        InventarioServicio inventarioServicio = inventarioServicio(0L);
        when(movimientoInventarioRepository.existsByInventarioServicioOrigen(inventarioServicio)).thenReturn(false);
        when(movimientoInventarioRepository.existsByInventarioServicioDestino(inventarioServicio)).thenReturn(false);
        assertDoesNotThrow(() -> inventarioServicioDeleteValidator.validate(inventarioServicio));

        when(movimientoInventarioRepository.existsByInventarioServicioDestino(inventarioServicio)).thenReturn(true);
        ValidationException servicioException = assertThrows(ValidationException.class, () ->
                inventarioServicioDeleteValidator.validate(inventarioServicio));
        assertEquals(List.of(
                "No se puede eliminar la asignacion porque existen movimientos de inventario asociados"
        ), servicioException.getErrors());
    }

    @Test
    void proveedorUpdateValidatorDebeCubrirReglasBasicas() {
        when(proveedorRepository.findByRuc("20123456743")).thenReturn(Optional.of(proveedor(1L, "20123456743", true)));
        assertDoesNotThrow(() -> proveedorUpdateValidator.validate(
                1L,
                new ProveedorUpdateRequest("20123456743", "Proveedor", null, "123456789", "Obs", true)
        ));

        when(proveedorRepository.findByRuc("20123456744")).thenReturn(Optional.of(proveedor(2L, "20123456744", true)));
        ValidationException exception = assertThrows(ValidationException.class, () ->
                proveedorUpdateValidator.validate(
                        1L,
                        new ProveedorUpdateRequest("20123456744", "", null, "1234567890", "x".repeat(256), null)
                ));

        assertEquals(List.of(
                "El nombre del proveedor no puede estar vacio",
                "El telefono no puede exceder 9 digitos",
                "Las observaciones son muy largas, maximo 255 caracteres",
                "El ruc ya existe"
        ), exception.getErrors());
    }

    @Test
    void servicioUpdateValidatorDebeRechazarServicioInexistente() {
        when(servicioRepository.existsByCodigo("SERV01")).thenReturn(false);
        ValidationException exception = assertThrows(ValidationException.class, () ->
                servicioUpdateValidator.validate("SERV01"));
        assertEquals(List.of("El servicio no existe"), exception.getErrors());
    }

    @Test
    void itemUpdateValidatorDebeCubrirErroresYCasoValido() {
        assertDoesNotThrow(() -> itemUpdateValidator.validate(1L, new ItemUpdateRequest(
                "Nombre",
                "Descripcion",
                TipoItem.MATERIAL,
                true,
                1L,
                "Obs"
        )));

        ValidationException exception = assertThrows(ValidationException.class, () ->
                itemUpdateValidator.validate(1L, new ItemUpdateRequest(
                        "",
                        "x".repeat(256),
                        TipoItem.MATERIAL,
                        true,
                        0L,
                        "y".repeat(256)
                )));

        assertEquals(List.of(
                "El nombre del item no puede estar vacio",
                "El stock minimo del item debe ser mayor que 0",
                "La descripcion del item es muy larga, maximo 255 caracteres",
                "Las observaciones del item es muy larga, maximo 255 caracteres"
        ), exception.getErrors());
    }

    @Test
    void movimientoCompraCreateValidatorDebeCubrirRamasClave() {
        autenticado();
        Item item = item(true);
        Proveedor proveedor = proveedor(1L, "20123456743", true);
        when(itemRepository.findByCodigoItem("ITM01")).thenReturn(Optional.of(item));
        when(proveedorRepository.findByCodigo("20123456743")).thenReturn(Optional.of(proveedor));

        assertDoesNotThrow(() -> movimientoCompraCreateValidator.validate(new MovimientoCompraCreateRequest(
                "ITM01",
                "SE01",
                "20123456743",
                "20123456743-001-123",
                null,
                null,
                null,
                1L,
                "Obs"
        )));

        when(itemRepository.findByCodigoItem("ITM01")).thenReturn(Optional.of(item(false)));
        when(proveedorRepository.findByCodigo("20123456743")).thenReturn(Optional.of(proveedor(1L, "20123456743", false)));

        ValidationException exception = assertThrows(ValidationException.class, () ->
                movimientoCompraCreateValidator.validate(new MovimientoCompraCreateRequest(
                        "ITM01",
                        "",
                        "20123456743",
                        "123",
                        "AB",
                        "1",
                        null,
                        0L,
                        "Obs"
                )));

        assertEquals(List.of(
                "La cantidad debe ser mayor a cero",
                "La compra debe indicar sede destino",
                "El item esta desactivado",
                "El proveedor esta desactivado",
                "Debe enviar numeroFactura o serieFactura+correlativoFactura",
                "El numero de factura tiene formato invalido",
                "El numero de factura no corresponde al proveedor"
        ), exception.getErrors());
    }

    @Test
    void facturaCompraValidatorDebeCubrirCreacionValidaYErrores() {
        Proveedor proveedor = proveedor(1L, "20123456743", true);
        when(proveedorRepository.findByCodigo("20123456743")).thenReturn(Optional.of(proveedor));
        when(facturaCompraRepository.existsByProveedorAndNumeroFactura(proveedor, "20123456743-001-123")).thenReturn(false);

        assertDoesNotThrow(() -> facturaCompraValidator.validateCreate(new FacturaCompraCreateRequest(
                "20123456743",
                "20123456743-001-123",
                null,
                null,
                LocalDate.of(2025, 1, 1),
                "Obs"
        )));

        when(proveedorRepository.findByCodigo("20123456744")).thenReturn(Optional.of(proveedor(2L, "20123456744", false)));
        ValidationException exception = assertThrows(ValidationException.class, () ->
                facturaCompraValidator.validateCreate(new FacturaCompraCreateRequest(
                        "20123456744",
                        "ABC",
                        null,
                        null,
                        null,
                        null
                )));

        assertEquals(List.of(
                "El proveedor esta desactivado",
                "El proveedor tiene RUC invalido",
                "El numero de factura tiene formato invalido"
        ), exception.getErrors());
    }

    @Test
    void solicitudItemsCreateValidatorDebeCubrirFlujoValidoYErroneo() {
        autenticado();
        when(itemRepository.findByCodigoItem("ITM01")).thenReturn(Optional.of(item(true)));

        assertDoesNotThrow(() -> solicitudItemsCreateValidator.validate(new SolicitudItemsCreateRequest(
                "CUAD01",
                "SERV01",
                "Obs",
                List.of(new SolicitudItemsDetalleRequest("ITM01", 1L))
        )));

        SecurityContextHolder.clearContext();

        ValidationException exception = assertThrows(ValidationException.class, () ->
                solicitudItemsCreateValidator.validate(new SolicitudItemsCreateRequest(
                        "",
                        "",
                        null,
                        Arrays.asList(
                                null,
                                new SolicitudItemsDetalleRequest("ITM01", 0L),
                                new SolicitudItemsDetalleRequest("ITM01", 1L),
                                new SolicitudItemsDetalleRequest("NOEXISTE", 1L)
                        )
                )));

        assertEquals(List.of(
                "El codigo de cuadrilla es obligatorio",
                "El codigo de servicio origen es obligatorio",
                "Los items de la solicitud no son validos",
                "La cantidad debe ser mayor a 0 para el item: ITM01",
                "No se permiten items duplicados en la solicitud",
                "El item no existe: NOEXISTE",
                "Usuario no autenticado"
        ), exception.getErrors());
    }

    @Test
    void conteoFisicoCreateValidatorDebeCubrirFlujoValidoYErroneo() {
        autenticado();

        assertDoesNotThrow(() -> conteoFisicoCreateValidator.validate(new ConteoFisicoCreateRequest(
                TipoInventarioConteo.SEDE,
                "SE01",
                "Obs",
                List.of(new ConteoFisicoDetalleRequest("ITM01", 1L, 1L, "ok"))
        )));

        SecurityContextHolder.clearContext();

        ValidationException exception = assertThrows(ValidationException.class, () ->
                conteoFisicoCreateValidator.validate(new ConteoFisicoCreateRequest(
                        null,
                        "",
                        null,
                        Arrays.asList(
                                null,
                                new ConteoFisicoDetalleRequest("ITM01", -1L, -1L, null),
                                new ConteoFisicoDetalleRequest("ITM01", 1L, 1L, null),
                                new ConteoFisicoDetalleRequest(null, 1L, 1L, null)
                        )
                )));

        assertEquals(List.of(
                "El tipo de inventario es obligatorio",
                "El codigo de ubicacion es obligatorio",
                "Los items del conteo no son validos",
                "El stock del sistema no puede ser negativo para el item: ITM01",
                "La cantidad fisica debe ser mayor o igual a 0 para el item: ITM01",
                "No se permiten items duplicados en el conteo",
                "El codigo de item es obligatorio",
                "Usuario no autenticado"
        ), exception.getErrors());
    }

    private void autenticado() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("USER01", "x", List.of())
        );
    }

    private User usuario(String identUsuario, boolean jefeCuadrilla, boolean enabled) {
        User user = new User();
        user.setId(1L);
        user.setIdentUsuario(identUsuario);
        user.setEnabled(enabled);
        Role role = new Role();
        role.setNombreRol(jefeCuadrilla ? "JEFE_CUADRILLA" : "LOGISTICA");
        user.setRoles(Set.of(role));
        return user;
    }

    private Cuadrilla cuadrilla(boolean enabled, boolean jefeEnabled) {
        Cuadrilla cuadrilla = new Cuadrilla();
        cuadrilla.setId(1L);
        cuadrilla.setCodigoCuadrilla("CUAD01");
        cuadrilla.setEnabled(enabled);
        cuadrilla.setJefeCuadrilla(usuario("USERJ", true, jefeEnabled));
        cuadrilla.setServicio(servicio(true));
        return cuadrilla;
    }

    private Servicio servicio(boolean enabled) {
        Servicio servicio = new Servicio();
        servicio.setId(1L);
        servicio.setCodigo("SERV01");
        servicio.setEnabled(enabled);
        return servicio;
    }

    private Item item(boolean enabled) {
        Item item = new Item();
        item.setId(1L);
        item.setCodigoItem("ITM01");
        item.setNombre("Item Uno");
        item.setEnabled(enabled);
        return item;
    }

    private Proveedor proveedor(Long id, String ruc, boolean enabled) {
        Proveedor proveedor = new Proveedor();
        proveedor.setId(id);
        proveedor.setCodigo("PROV01");
        proveedor.setRuc(ruc);
        proveedor.setEnabled(enabled);
        return proveedor;
    }

    private Sede sede(boolean enabled) {
        Sede sede = new Sede();
        sede.setId(1L);
        sede.setCodigo("SE01");
        sede.setEnabled(enabled);
        return sede;
    }

    private InventarioSede inventarioSede(long stock) {
        InventarioSede inventarioSede = new InventarioSede();
        inventarioSede.setId(1L);
        inventarioSede.setStock(stock);
        inventarioSede.setItem(item(true));
        inventarioSede.setSede(sede(true));
        return inventarioSede;
    }

    private InventarioServicio inventarioServicio(long stockActual) {
        InventarioServicio inventarioServicio = new InventarioServicio();
        inventarioServicio.setId(1L);
        inventarioServicio.setStockActual(stockActual);
        inventarioServicio.setItem(item(true));
        inventarioServicio.setServicio(servicio(true));
        return inventarioServicio;
    }
}
