package com.pilli3800.inventario.service;

import com.pilli3800.inventario.data.dto.request.conteofisico.ConteoFisicoCreateRequest;
import com.pilli3800.inventario.data.dto.request.conteofisico.ConteoFisicoDetalleRequest;
import com.pilli3800.inventario.data.dto.request.conteofisico.ConteoFisicoSearchRequest;
import com.pilli3800.inventario.data.dto.response.ConteoFisicoDashboardDto;
import com.pilli3800.inventario.data.dto.response.ConteoFisicoDashboardResumenDto;
import com.pilli3800.inventario.data.dto.response.ConteoFisicoDto;
import com.pilli3800.inventario.data.models.InventarioSede;
import com.pilli3800.inventario.data.models.InventarioServicio;
import com.pilli3800.inventario.data.models.Sede;
import com.pilli3800.inventario.data.models.Servicio;
import com.pilli3800.inventario.data.models.conteofisico.ConteoFisico;
import com.pilli3800.inventario.data.models.conteofisico.ConteoFisicoDetalle;
import com.pilli3800.inventario.data.models.enums.TipoInventarioConteo;
import com.pilli3800.inventario.data.models.item.Item;
import com.pilli3800.inventario.data.models.user.User;
import com.pilli3800.inventario.exception.ValidationException;
import com.pilli3800.inventario.repository.ConteoFisicoRepository;
import com.pilli3800.inventario.repository.InventarioSedeRepository;
import com.pilli3800.inventario.repository.InventarioServicioRepository;
import com.pilli3800.inventario.repository.ItemRepository;
import com.pilli3800.inventario.repository.SedeRepository;
import com.pilli3800.inventario.repository.ServicioRepository;
import com.pilli3800.inventario.repository.UserRepository;
import com.pilli3800.inventario.validator.ConteoFisicoCreateValidator;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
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

import java.io.ByteArrayInputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ConteoFisicoServiceTest {

    @Mock
    private ConteoFisicoRepository conteoFisicoRepository;
    @Mock
    private ConteoFisicoCreateValidator createValidator;
    @Mock
    private UserService userService;
    @Mock
    private UserRepository userRepository;
    @Mock
    private SedeRepository sedeRepository;
    @Mock
    private ServicioRepository servicioRepository;
    @Mock
    private ItemRepository itemRepository;
    @Mock
    private InventarioSedeRepository inventarioSedeRepository;
    @Mock
    private InventarioServicioRepository inventarioServicioRepository;

    @InjectMocks
    private ConteoFisicoService conteoFisicoService;

    private User usuario;
    private Sede sede;
    private Servicio servicio;
    private Item item;

    @BeforeEach
    void setUp() {
        usuario = new User();
        usuario.setId(1L);
        usuario.setIdentUsuario("USER01");
        usuario.setNombres("Juan");
        usuario.setApellidos("Perez");

        sede = new Sede();
        sede.setId(1L);
        sede.setCodigo("SE");
        sede.setNombre("Sede Uno");
        sede.setEnabled(true);

        servicio = new Servicio();
        servicio.setId(1L);
        servicio.setCodigo("SERV01");
        servicio.setNombre("Servicio Uno");
        servicio.setEnabled(true);

        item = new Item();
        item.setId(1L);
        item.setCodigoItem("ITM001");
        item.setNombre("Item Uno");
        item.setEnabled(true);
        item.setStockMinimo(5L);
    }

    @Test
    void debeCrearConteoDeSede() {
        when(userService.getIdentUsuario()).thenReturn("USER01");
        when(userRepository.findByIdentUsuario("USER01")).thenReturn(Optional.of(usuario));
        when(sedeRepository.findByCodigo("SE")).thenReturn(Optional.of(sede));
        when(itemRepository.findByCodigoItem("ITM001")).thenReturn(Optional.of(item));
        when(inventarioSedeRepository.findByItemIdAndSedeId(1L, 1L)).thenReturn(Optional.of(inventarioSede(10L)));
        when(conteoFisicoRepository.save(any(ConteoFisico.class))).thenAnswer(invocation -> {
            ConteoFisico conteo = invocation.getArgument(0);
            conteo.setId(10L);
            conteo.setFechaConteo(LocalDateTime.of(2025, 1, 10, 10, 0));
            return conteo;
        });

        ConteoFisicoDto dto = conteoFisicoService.crearConteo(new ConteoFisicoCreateRequest(
                TipoInventarioConteo.SEDE,
                "SE",
                "Obs",
                List.of(new ConteoFisicoDetalleRequest("ITM001", 10L, 8L, "Diferencia"))
        ));

        assertEquals(TipoInventarioConteo.SEDE, dto.tipoInventario());
        assertEquals("SE", dto.codigoUbicacion());
        assertEquals(1, dto.totalItems());
        assertEquals(1L, dto.itemsConDiscrepancia());
    }

    @Test
    void debeCrearConteoDeServicio() {
        when(userService.getIdentUsuario()).thenReturn("USER01");
        when(userRepository.findByIdentUsuario("USER01")).thenReturn(Optional.of(usuario));
        when(servicioRepository.findByCodigo("SERV01")).thenReturn(Optional.of(servicio));
        when(itemRepository.findByCodigoItem("ITM001")).thenReturn(Optional.of(item));
        when(inventarioServicioRepository.findByServicioIdAndItemId(1L, 1L)).thenReturn(Optional.of(inventarioServicio(10L)));
        when(conteoFisicoRepository.save(any(ConteoFisico.class))).thenAnswer(invocation -> {
            ConteoFisico conteo = invocation.getArgument(0);
            conteo.setId(11L);
            conteo.setFechaConteo(LocalDateTime.of(2025, 1, 10, 10, 0));
            return conteo;
        });

        ConteoFisicoDto dto = conteoFisicoService.crearConteo(new ConteoFisicoCreateRequest(
                TipoInventarioConteo.SERVICIO,
                "SERV01",
                null,
                List.of(new ConteoFisicoDetalleRequest("ITM001", 10L, 10L, null))
        ));

        assertEquals(TipoInventarioConteo.SERVICIO, dto.tipoInventario());
        assertEquals("SERV01", dto.codigoUbicacion());
    }

    @Test
    void debeFallarSiStockNoCoincide() {
        when(userService.getIdentUsuario()).thenReturn("USER01");
        when(userRepository.findByIdentUsuario("USER01")).thenReturn(Optional.of(usuario));
        when(sedeRepository.findByCodigo("SE")).thenReturn(Optional.of(sede));
        when(itemRepository.findByCodigoItem("ITM001")).thenReturn(Optional.of(item));
        when(inventarioSedeRepository.findByItemIdAndSedeId(1L, 1L)).thenReturn(Optional.of(inventarioSede(10L)));

        assertThrows(RuntimeException.class, () -> conteoFisicoService.crearConteo(new ConteoFisicoCreateRequest(
                TipoInventarioConteo.SEDE,
                "SE",
                null,
                List.of(new ConteoFisicoDetalleRequest("ITM001", 9L, 8L, null))
        )));
    }

    @Test
    void debeConstruirDashboard() {
        when(conteoFisicoRepository.obtenerResumenDashboard(any(), any(), any(), any(), any(), any()))
                .thenReturn(new ConteoFisicoDashboardResumenDto(2L, 3L, 4L, 1L, 10L, 8L, 2L));

        ConteoFisicoDashboardDto dashboard = conteoFisicoService.getDashboard(
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2025, 1, 31),
                null,
                null,
                null
        );

        assertEquals(2L, dashboard.totalConteos());
        assertEquals(20.0d, dashboard.porcentajeDiscrepancia());
    }

    @Test
    void debeExportarConteoAExcel() throws Exception {
        ConteoFisico conteo = conteoBase(TipoInventarioConteo.SEDE);
        when(conteoFisicoRepository.findById(10L)).thenReturn(Optional.of(conteo));

        byte[] bytes = conteoFisicoService.generarExcelConteo(10L);

        try (Workbook workbook = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            Sheet sheet = workbook.getSheet("Conteo Fisico");
            Row title = sheet.getRow(0);
            Row data = sheet.getRow(2);

            assertEquals("Reporte de Conteo Fisico", title.getCell(0).getStringCellValue());
            assertEquals("Nro Reporte", data.getCell(0).getStringCellValue());
            assertEquals("CF-000010", data.getCell(1).getStringCellValue());
        }
    }

    @Test
    void debeExportarConteoAPdf() {
        ConteoFisico conteo = conteoBase(TipoInventarioConteo.SERVICIO);
        when(conteoFisicoRepository.findById(10L)).thenReturn(Optional.of(conteo));

        byte[] bytes = conteoFisicoService.generarPdfConteo(10L);

        assertTrue(bytes.length > 0);
    }

    @Test
    void debeFallarSiUsuarioNoAutenticado() {
        when(userService.getIdentUsuario()).thenReturn(null);

        assertThrows(ValidationException.class, () -> conteoFisicoService.crearConteo(new ConteoFisicoCreateRequest(
                TipoInventarioConteo.SEDE,
                "SE",
                null,
                List.of(new ConteoFisicoDetalleRequest("ITM001", 10L, 10L, null))
        )));
    }

    @Test
    void debeFallarSiItemDesactivado() {
        Item itemDesactivado = new Item();
        itemDesactivado.setId(1L);
        itemDesactivado.setCodigoItem("ITM001");
        itemDesactivado.setNombre("Item Uno");
        itemDesactivado.setEnabled(false);

        when(userService.getIdentUsuario()).thenReturn("USER01");
        when(userRepository.findByIdentUsuario("USER01")).thenReturn(Optional.of(usuario));
        when(sedeRepository.findByCodigo("SE")).thenReturn(Optional.of(sede));
        when(itemRepository.findByCodigoItem("ITM001")).thenReturn(Optional.of(itemDesactivado));

        assertThrows(ValidationException.class, () -> conteoFisicoService.crearConteo(new ConteoFisicoCreateRequest(
                TipoInventarioConteo.SEDE,
                "SE",
                null,
                List.of(new ConteoFisicoDetalleRequest("ITM001", 10L, 10L, null))
        )));
    }

    @Test
    void debeFallarSiConteoNoExiste() {
        when(conteoFisicoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ValidationException.class, () -> conteoFisicoService.getConteo(99L));
    }

    private ConteoFisico conteoBase(TipoInventarioConteo tipoInventario) {
        ConteoFisico conteo = new ConteoFisico();
        conteo.setId(10L);
        conteo.setTipoInventario(tipoInventario);
        conteo.setUsuario(usuario);
        conteo.setFechaConteo(LocalDateTime.of(2025, 1, 10, 10, 0));
        conteo.setObservaciones("Obs");

        if (tipoInventario == TipoInventarioConteo.SEDE) {
            conteo.setSede(sede);
        } else {
            conteo.setServicio(servicio);
        }

        ConteoFisicoDetalle detalle = new ConteoFisicoDetalle();
        detalle.setConteo(conteo);
        detalle.setItem(item);
        detalle.setStockSistema(10L);
        detalle.setCantidadFisica(8L);
        detalle.setDiferencia(-2L);
        detalle.setObservacion("Dif");
        conteo.getDetalles().add(detalle);
        return conteo;
    }

    private InventarioSede inventarioSede(long stock) {
        InventarioSede inventarioSede = new InventarioSede();
        inventarioSede.setItem(item);
        inventarioSede.setSede(sede);
        inventarioSede.setStock(stock);
        return inventarioSede;
    }

    private InventarioServicio inventarioServicio(long stock) {
        InventarioServicio inventarioServicio = new InventarioServicio();
        inventarioServicio.setItem(item);
        inventarioServicio.setServicio(servicio);
        inventarioServicio.setStockActual(stock);
        return inventarioServicio;
    }
}
