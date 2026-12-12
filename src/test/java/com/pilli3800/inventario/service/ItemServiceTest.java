package com.pilli3800.inventario.service;

import com.pilli3800.inventario.data.dto.request.ItemCreateRequest;
import com.pilli3800.inventario.data.dto.request.ItemSearchRequest;
import com.pilli3800.inventario.data.dto.request.ItemUpdateRequest;
import com.pilli3800.inventario.data.dto.response.ItemDto;
import com.pilli3800.inventario.data.models.enums.TipoItem;
import com.pilli3800.inventario.data.models.item.Item;
import com.pilli3800.inventario.repository.ItemRepository;
import com.pilli3800.inventario.repository.MovimientoInventarioRepository;
import com.pilli3800.inventario.validator.ItemUpdateValidator;
import com.pilli3800.inventario.validator.ItemValidator;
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
import org.springframework.mock.web.MockMultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ItemServiceTest {

    @Mock
    private ItemRepository itemRepository;
    @Mock
    private MovimientoInventarioRepository movimientoInventarioRepository;
    @Mock
    private ItemValidator itemValidator;
    @Mock
    private ItemUpdateValidator itemUpdateValidator;
    @Mock
    private ItemImageStorageService itemImageStorageService;

    @InjectMocks
    private ItemService itemService;

    private Item item;

    @BeforeEach
    void setUp() {
        item = new Item();
        item.setId(1L);
        item.setCodigoItem("ITM001");
        item.setTipo(TipoItem.MATERIAL);
        item.setNombre("Item Uno");
        item.setDescripcion("Descripcion");
        item.setEnabled(true);
        item.setStockMinimo(5L);
        item.setObservaciones("Obs");
    }

    @Test
    void debeObtenerItem() {
        when(itemRepository.findByCodigoItem("ITM001")).thenReturn(Optional.of(item));

        ItemDto dto = itemService.getItem("ITM001");

        assertEquals("ITM001", dto.codigoItem());
    }

    @Test
    void debeCrearItem() {
        when(itemRepository.save(any(Item.class))).thenAnswer(invocation -> invocation.getArgument(0));
        ItemCreateRequest request = new ItemCreateRequest(
                TipoItem.MATERIAL,
                "Item Nuevo",
                "Desc",
                "itm002",
                3L,
                "Obs"
        );

        ItemDto dto = itemService.createItem(request);

        assertEquals("ITM002", dto.codigoItem());
        verify(itemValidator).validate(request);
    }

    @Test
    void debeActualizarItem() {
        when(itemRepository.findByCodigoItem("ITM001")).thenReturn(Optional.of(item));
        when(itemRepository.save(any(Item.class))).thenAnswer(invocation -> invocation.getArgument(0));
        ItemUpdateRequest request = new ItemUpdateRequest(
                "Item Nuevo",
                "Desc nueva",
                TipoItem.EQUIPO,
                false,
                2L,
                "Obs nueva"
        );

        ItemDto dto = itemService.updateItem("ITM001", request);

        assertEquals("Item Nuevo", dto.nombre());
        assertFalse(dto.enabled());
        verify(itemUpdateValidator).validate(1L, request);
    }

    @Test
    void debeHabilitarYDeshabilitarItem() {
        when(itemRepository.findByCodigoItem("ITM001")).thenReturn(Optional.of(item));
        when(itemRepository.save(any(Item.class))).thenAnswer(invocation -> invocation.getArgument(0));

        itemService.disableItem("ITM001");
        assertFalse(item.isEnabled());

        when(itemRepository.findByCodigoItem("ITM001")).thenReturn(Optional.of(item));
        itemService.enableItem("ITM001");
        assertEquals(true, item.isEnabled());
    }

    @Test
    void debeActualizarImagenDelItem() throws IOException {
        when(itemRepository.findByCodigoItem("ITM001")).thenReturn(Optional.of(item));
        when(itemImageStorageService.guardarImagenItem(eq("ITM001"), any(org.springframework.web.multipart.MultipartFile.class), isNull()))
                .thenReturn("/img/ITM001.jpg");
        when(itemRepository.save(any(Item.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ItemDto dto = itemService.updateImagenItem("ITM001", new MockMultipartFile(
                "file",
                "item.jpg",
                "image/jpeg",
                new byte[]{1, 2, 3}
        ));

        assertEquals("/img/ITM001.jpg", dto.imagenUrl());
    }

    @Test
    void debeEliminarImagenDelItem() throws IOException {
        when(itemRepository.findByCodigoItem("ITM001")).thenReturn(Optional.of(item));
        when(itemRepository.save(any(Item.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ItemDto dto = itemService.deleteImagenItem("ITM001");

        assertEquals(null, dto.imagenUrl());
        verify(itemImageStorageService).eliminarImagen(null);
    }

    @Test
    void debeListarItemsYExportar() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);
        when(itemRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(new PageImpl<>(List.of(item)));
        when(itemRepository.findAll(any(Specification.class))).thenReturn(List.of(item));

        Page<ItemDto> page = itemService.getItems(new ItemSearchRequest(null, null, null, null), pageable);
        assertEquals(1L, page.getTotalElements());

        byte[] bytes = itemService.exportItemsToExcel(new ItemSearchRequest(null, null, null, null));
        try (Workbook workbook = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            Sheet sheet = workbook.getSheet("Items");
            Row header = sheet.getRow(0);
            Row data = sheet.getRow(1);
            assertEquals("ID", header.getCell(0).getStringCellValue());
            assertEquals("ITM001", data.getCell(3).getStringCellValue());
        }
    }
}
