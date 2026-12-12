package com.pilli3800.inventario.service;

import com.pilli3800.inventario.data.dto.request.movimientos.MovimientoInventarioCreateRequest;
import com.pilli3800.inventario.data.models.Cuadrilla;
import com.pilli3800.inventario.data.models.FacturaCompra;
import com.pilli3800.inventario.data.models.InventarioSede;
import com.pilli3800.inventario.data.models.InventarioServicio;
import com.pilli3800.inventario.data.models.Proveedor;
import com.pilli3800.inventario.data.models.Sede;
import com.pilli3800.inventario.data.models.Servicio;
import com.pilli3800.inventario.data.models.enums.TipoMovimiento;
import com.pilli3800.inventario.data.models.item.Item;
import com.pilli3800.inventario.data.models.user.Role;
import com.pilli3800.inventario.data.models.user.User;
import com.pilli3800.inventario.exception.ValidationException;
import com.pilli3800.inventario.repository.CuadrillaRepository;
import com.pilli3800.inventario.repository.FacturaCompraRepository;
import com.pilli3800.inventario.repository.ItemRepository;
import com.pilli3800.inventario.repository.MovimientoInventarioRepository;
import com.pilli3800.inventario.repository.ProveedorRepository;
import com.pilli3800.inventario.repository.SedeRepository;
import com.pilli3800.inventario.repository.ServicioRepository;
import com.pilli3800.inventario.repository.UserRepository;
import com.pilli3800.inventario.validator.MovimientoCompraCreateValidator;
import com.pilli3800.inventario.validator.MovimientoInventarioCreateValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MovimientoInventarioServiceTest {

    @Mock
    private ItemRepository itemRepository;
    @Mock
    private SedeRepository sedeRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private MovimientoInventarioCreateValidator createValidator;
    @Mock
    private MovimientoCompraCreateValidator compraCreateValidator;
    @Mock
    private InventarioSedeService inventarioSedeService;
    @Mock
    private InventarioServicioService inventarioServicioService;
    @Mock
    private FacturaCompraService facturaCompraService;
    @Mock
    private UserService userService;
    @Mock
    private MovimientoInventarioRepository movimientoInventarioRepository;
    @Mock
    private CuadrillaRepository cuadrillaRepository;
    @Mock
    private ServicioRepository servicioRepository;
    @Mock
    private ProveedorRepository proveedorRepository;

    @InjectMocks
    private MovimientoInventarioService movimientoInventarioService;

    private Item item;
    private Sede sedeOrigen;
    private Sede sedeDestino;
    private Servicio servicio;
    private User usuarioLogistica;
    private User usuarioJefe;
    private Cuadrilla cuadrilla;
    private Proveedor proveedor;

    @BeforeEach
    void setUp() {
        item = new Item();
        item.setId(1L);
        item.setCodigoItem("ITM001");
        item.setNombre("Item Uno");
        item.setEnabled(true);

        sedeOrigen = new Sede();
        sedeOrigen.setId(1L);
        sedeOrigen.setCodigo("SE");
        sedeOrigen.setNombre("Origen");
        sedeOrigen.setEnabled(true);

        sedeDestino = new Sede();
        sedeDestino.setId(2L);
        sedeDestino.setCodigo("SD");
        sedeDestino.setNombre("Destino");
        sedeDestino.setEnabled(true);

        servicio = new Servicio();
        servicio.setId(1L);
        servicio.setCodigo("SERV01");
        servicio.setNombre("Servicio");
        servicio.setEnabled(true);

        usuarioLogistica = user("USER01", "LOGISTICA");
        usuarioJefe = user("USER02", "JEFE_CUADRILLA");

        cuadrilla = new Cuadrilla();
        cuadrilla.setId(1L);
        cuadrilla.setCodigoCuadrilla("CUAD01");
        cuadrilla.setJefeCuadrilla(usuarioJefe);
        cuadrilla.setServicio(servicio);
        cuadrilla.setEnabled(true);

        proveedor = new Proveedor();
        proveedor.setId(1L);
        proveedor.setCodigo("PROV0001");
        proveedor.setRuc("20546612342");
        proveedor.setNombre("Proveedor");
    }

    @Test
    void debeRegistrarEntrada() {
        InventarioSede inventario = inventarioSede(0L);
        prepararUsuarioLogistica();
        when(itemRepository.findByCodigoItem("ITM001")).thenReturn(Optional.of(item));
        when(sedeRepository.findByCodigo("SD")).thenReturn(Optional.of(sedeDestino));
        when(inventarioSedeService.obtenerOcrear(item, sedeDestino)).thenReturn(inventario);

        movimientoInventarioService.registrarMovimiento(new MovimientoInventarioCreateRequest(
                TipoMovimiento.ENTRADA,
                "ITM001",
                null,
                "SD",
                null,
                null,
                null,
                null,
                null,
                null,
                3L,
                "Obs",
                null
        ));

        assertEquals(3L, inventario.getStock());
    }

    @Test
    void debeRegistrarCompra() {
        InventarioSede inventario = inventarioSede(0L);
        FacturaCompra factura = new FacturaCompra();
        factura.setId(1L);
        factura.setProveedor(proveedor);
        factura.setNumeroFactura(proveedor.getRuc() + "-001-000123");
        prepararUsuarioLogistica();
        when(itemRepository.findByCodigoItem("ITM001")).thenReturn(Optional.of(item));
        when(sedeRepository.findByCodigo("SD")).thenReturn(Optional.of(sedeDestino));
        when(proveedorRepository.findByCodigo("PROV0001")).thenReturn(Optional.of(proveedor));
        when(facturaCompraService.obtenerOCrearParaCompra(eq("PROV0001"), any(), any(), any(), any()))
                .thenReturn(factura);
        when(inventarioSedeService.obtenerOcrear(item, sedeDestino)).thenReturn(inventario);

        movimientoInventarioService.registrarMovimiento(new MovimientoInventarioCreateRequest(
                TipoMovimiento.COMPRA,
                "ITM001",
                null,
                "SD",
                null,
                "PROV0001",
                "PROV0001-001-000123",
                null,
                null,
                LocalDate.of(2025, 1, 10),
                4L,
                "Obs",
                null
        ));

        assertEquals(4L, inventario.getStock());
    }

    @Test
    void debeRegistrarSalida() {
        InventarioSede inventario = inventarioSede(5L);
        prepararUsuarioJefe();
        when(itemRepository.findByCodigoItem("ITM001")).thenReturn(Optional.of(item));
        when(sedeRepository.findByCodigo("SE")).thenReturn(Optional.of(sedeOrigen));
        when(cuadrillaRepository.findByCodigoCuadrilla("CUAD01")).thenReturn(Optional.of(cuadrilla));
        when(inventarioSedeService.obtenerExistente(item, sedeOrigen)).thenReturn(inventario);

        movimientoInventarioService.registrarMovimiento(new MovimientoInventarioCreateRequest(
                TipoMovimiento.SALIDA,
                "ITM001",
                "SE",
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                2L,
                "Obs",
                "CUAD01"
        ));

        assertEquals(3L, inventario.getStock());
    }

    @Test
    void debeRegistrarTransferencia() {
        InventarioSede origen = inventarioSede(5L);
        InventarioSede destino = inventarioSede(0L);
        prepararUsuarioLogistica();
        when(itemRepository.findByCodigoItem("ITM001")).thenReturn(Optional.of(item));
        when(sedeRepository.findByCodigo("SE")).thenReturn(Optional.of(sedeOrigen));
        when(sedeRepository.findByCodigo("SD")).thenReturn(Optional.of(sedeDestino));
        when(inventarioSedeService.obtenerExistente(item, sedeOrigen)).thenReturn(origen);
        when(inventarioSedeService.obtenerOcrear(item, sedeDestino)).thenReturn(destino);

        movimientoInventarioService.registrarMovimiento(new MovimientoInventarioCreateRequest(
                TipoMovimiento.TRANSFERENCIA,
                "ITM001",
                "SE",
                "SD",
                null,
                null,
                null,
                null,
                null,
                null,
                2L,
                "Obs",
                null
        ));

        assertEquals(3L, origen.getStock());
        assertEquals(2L, destino.getStock());
    }

    @Test
    void debeRegistrarAjusteEnServicioConStockNegativo() {
        InventarioServicio inventario = inventarioServicio(5L);
        prepararUsuarioLogistica();
        when(itemRepository.findByCodigoItem("ITM001")).thenReturn(Optional.of(item));
        when(servicioRepository.findByCodigo("SERV01")).thenReturn(Optional.of(servicio));
        when(inventarioServicioService.obtenerExistente(item, servicio)).thenReturn(inventario);

        movimientoInventarioService.registrarMovimiento(new MovimientoInventarioCreateRequest(
                TipoMovimiento.AJUSTE,
                "ITM001",
                null,
                null,
                "SERV01",
                null,
                null,
                null,
                null,
                null,
                -2L,
                "Obs",
                null
        ));

        assertEquals(3L, inventario.getStockActual());
    }

    @Test
    void debeRegistrarSalidaACuadrilla() {
        InventarioServicio inventario = inventarioServicio(5L);
        prepararUsuarioJefe();
        when(itemRepository.findByCodigoItem("ITM001")).thenReturn(Optional.of(item));
        when(cuadrillaRepository.findByCodigoCuadrilla("CUAD01")).thenReturn(Optional.of(cuadrilla));
        when(inventarioServicioService.obtenerExistente(item, servicio)).thenReturn(inventario);

        movimientoInventarioService.registrarMovimiento(new MovimientoInventarioCreateRequest(
                TipoMovimiento.SALIDA_CUADRILLA,
                "ITM001",
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                2L,
                "Obs",
                "CUAD01"
        ));

        assertEquals(3L, inventario.getStockActual());
    }

    @Test
    void debeRegistrarRetornoASede() {
        InventarioServicio inventarioServicio = inventarioServicio(4L);
        InventarioSede inventarioSede = inventarioSede(0L);
        prepararUsuarioLogistica();
        when(itemRepository.findByCodigoItem("ITM001")).thenReturn(Optional.of(item));
        when(servicioRepository.findByCodigo("SERV01")).thenReturn(Optional.of(servicio));
        when(sedeRepository.findByCodigo("SD")).thenReturn(Optional.of(sedeDestino));
        when(inventarioServicioService.obtenerExistente(item, servicio)).thenReturn(inventarioServicio);
        when(inventarioSedeService.obtenerOcrear(item, sedeDestino)).thenReturn(inventarioSede);

        movimientoInventarioService.registrarMovimiento(new MovimientoInventarioCreateRequest(
                TipoMovimiento.RETORNO_A_SEDE,
                "ITM001",
                null,
                "SD",
                "SERV01",
                null,
                null,
                null,
                null,
                null,
                1L,
                "Obs",
                null
        ));

        assertEquals(3L, inventarioServicio.getStockActual());
        assertEquals(1L, inventarioSede.getStock());
    }

    @Test
    void debeFallarSiNoTienePermisoParaTransferenciaServicio() {
        prepararUsuarioJefe();
        when(itemRepository.findByCodigoItem("ITM001")).thenReturn(Optional.of(item));

        assertThrows(ValidationException.class, () -> movimientoInventarioService.registrarMovimiento(new MovimientoInventarioCreateRequest(
                TipoMovimiento.TRANSFERENCIA_SERVICIO,
                "ITM001",
                "SE",
                null,
                "SERV01",
                null,
                null,
                null,
                null,
                null,
                1L,
                "Obs",
                null
        )));
    }

    @Test
    void debeRechazarDevolucionDirecta() {
        assertThrows(ValidationException.class, () -> movimientoInventarioService.registrarMovimiento(
                new MovimientoInventarioCreateRequest(
                        TipoMovimiento.DEVOLUCION,
                        "ITM001",
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        1L,
                        "Obs",
                        null
                )));
    }

    private void prepararUsuarioLogistica() {
        when(userService.getIdentUsuario()).thenReturn("USER01");
        when(userRepository.findByIdentUsuario("USER01")).thenReturn(Optional.of(usuarioLogistica));
    }

    private void prepararUsuarioJefe() {
        when(userService.getIdentUsuario()).thenReturn("USER02");
        when(userRepository.findByIdentUsuario("USER02")).thenReturn(Optional.of(usuarioJefe));
    }

    private User user(String identUsuario, String rol) {
        User user = new User();
        user.setId("USER02".equals(identUsuario) ? 2L : 1L);
        user.setIdentUsuario(identUsuario);
        user.setNombres("Nombre");
        user.setApellidos("Apellido");
        user.setDni("12345678");
        user.setEnabled(true);

        Role role = new Role();
        role.setNombreRol(rol);
        user.setRoles(Set.of(role));
        return user;
    }

    private InventarioSede inventarioSede(long stock) {
        InventarioSede inventario = new InventarioSede();
        inventario.setItem(item);
        inventario.setSede(sedeOrigen);
        inventario.setStock(stock);
        return inventario;
    }

    private InventarioServicio inventarioServicio(long stock) {
        InventarioServicio inventario = new InventarioServicio();
        inventario.setItem(item);
        inventario.setServicio(servicio);
        inventario.setStockActual(stock);
        return inventario;
    }
}
