package com.pilli3800.inventario.service;

import com.pilli3800.inventario.data.dto.request.InventarioSedeCreateRequest;
import com.pilli3800.inventario.data.dto.request.InventarioSedeSearchRequest;
import com.pilli3800.inventario.data.models.InventarioSede;
import com.pilli3800.inventario.data.models.Sede;
import com.pilli3800.inventario.data.models.enums.TipoItem;
import com.pilli3800.inventario.data.models.item.Item;
import com.pilli3800.inventario.repository.InventarioSedeRepository;
import com.pilli3800.inventario.repository.ItemRepository;
import com.pilli3800.inventario.repository.SedeRepository;
import com.pilli3800.inventario.validator.InventarioSedeDeleteValidator;
import com.pilli3800.inventario.validator.InventarioSedeValidator;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InventarioSedeServiceTest {

    @Mock
    private InventarioSedeRepository inventarioSedeRepository;
    @Mock
    private ItemRepository itemRepository;
    @Mock
    private SedeRepository sedeRepository;
    @Mock
    private InventarioSedeValidator inventarioSedeValidator;
    @Mock
    private InventarioSedeDeleteValidator inventarioSedeDeleteValidator;

    @InjectMocks
    private InventarioSedeService inventarioSedeService;

    private Item item;
    private Sede sede;
    private InventarioSede inventario;

    @BeforeEach
    void setUp() {
        item = new Item();
        item.setId(1L);
        item.setCodigoItem("ITM001");
        item.setNombre("Item Uno");
        item.setEnabled(true);
        item.setTipo(TipoItem.MATERIAL);
        item.setStockMinimo(5L);

        sede = new Sede();
        sede.setId(1L);
        sede.setCodigo("SE");
        sede.setNombre("Sede Uno");
        sede.setEnabled(true);

        inventario = new InventarioSede();
        inventario.setId(1L);
        inventario.setItem(item);
        inventario.setSede(sede);
        inventario.setStock(10L);
    }

    @Test
    void debeListarInventario() {
        Pageable pageable = PageRequest.of(0, 10);
        when(inventarioSedeRepository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(inventario)));

        Page<?> page = inventarioSedeService.getInventario(
                new InventarioSedeSearchRequest(null, null, null, null, null, null),
                pageable
        );

        assertEquals(1L, page.getTotalElements());
    }

    @Test
    void debeObtenerStockPorSede() {
        when(sedeRepository.findByCodigo("SE")).thenReturn(Optional.of(sede));
        when(itemRepository.findByCodigoItem("ITM001")).thenReturn(Optional.of(item));
        when(inventarioSedeRepository.findByItemIdAndSedeId(1L, 1L)).thenReturn(Optional.of(inventario));

        Long stock = inventarioSedeService.obtenerStockPorSede("SE", "ITM001");

        assertEquals(10L, stock);
    }

    @Test
    void debeAsignarItemASede() {
        when(itemRepository.findByCodigoItem("ITM001")).thenReturn(Optional.of(item));
        when(sedeRepository.findByCodigo("SE")).thenReturn(Optional.of(sede));

        inventarioSedeService.asignarItemASede(new InventarioSedeCreateRequest("ITM001", "SE"));

        verify(inventarioSedeValidator).validate(new InventarioSedeCreateRequest("ITM001", "SE"));
        verify(inventarioSedeRepository).save(any(InventarioSede.class));
    }

    @Test
    void debeEliminarAsignacion() {
        when(inventarioSedeRepository.findById(1L)).thenReturn(Optional.of(inventario));

        inventarioSedeService.eliminarAsignacion(1L);

        verify(inventarioSedeDeleteValidator).validate(inventario);
        verify(inventarioSedeRepository).delete(inventario);
    }

    @Test
    void debeFallarSiAsignacionNoExiste() {
        when(inventarioSedeRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> inventarioSedeService.eliminarAsignacion(1L));
    }

    @Test
    void debeExportarInventarioAExcel() throws Exception {
        when(inventarioSedeRepository.findAll(any(Specification.class))).thenReturn(List.of(inventario));

        byte[] bytes = inventarioSedeService.exportInventarioToExcel(
                new InventarioSedeSearchRequest(null, null, null, null, null, null)
        );

        try (Workbook workbook = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            Sheet sheet = workbook.getSheet("Inventario");
            Row header = sheet.getRow(0);
            Row data = sheet.getRow(1);

            assertEquals("Sede", header.getCell(1).getStringCellValue());
            assertEquals("SE", data.getCell(1).getStringCellValue());
            assertEquals("ITM001", data.getCell(2).getStringCellValue());
        }
    }
}
