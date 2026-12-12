package com.pilli3800.inventario.service;

import com.pilli3800.inventario.data.dto.request.ProveedorCreateRequest;
import com.pilli3800.inventario.data.dto.request.ProveedorSearchRequest;
import com.pilli3800.inventario.data.dto.request.ProveedorUpdateRequest;
import com.pilli3800.inventario.data.dto.response.ProveedorDto;
import com.pilli3800.inventario.data.models.Proveedor;
import com.pilli3800.inventario.repository.ProveedorRepository;
import com.pilli3800.inventario.validator.ProveedorUpdateValidator;
import com.pilli3800.inventario.validator.ProveedorValidator;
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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProveedorServiceTest {

    @Mock
    private ProveedorRepository proveedorRepository;
    @Mock
    private ProveedorValidator proveedorValidator;
    @Mock
    private ProveedorUpdateValidator proveedorUpdateValidator;

    @InjectMocks
    private ProveedorService proveedorService;

    private Proveedor proveedor;

    @BeforeEach
    void setUp() {
        proveedor = new Proveedor();
        proveedor.setId(1L);
        proveedor.setCodigo("PROV0001");
        proveedor.setRuc("20546612345");
        proveedor.setNombre("Proveedor Uno");
        proveedor.setEmail("prov@test.com");
        proveedor.setTelefono("987654321");
        proveedor.setObservaciones("Obs");
        proveedor.setEnabled(true);
    }

    @Test
    void debeObtenerProveedor() {
        when(proveedorRepository.findByCodigo("PROV0001")).thenReturn(Optional.of(proveedor));

        ProveedorDto dto = proveedorService.getProveedor("PROV0001");

        assertEquals("PROV0001", dto.codigo());
        assertEquals("Proveedor Uno", dto.nombre());
    }

    @Test
    void debeLanzarErrorSiProveedorNoExiste() {
        when(proveedorRepository.findByCodigo("PROV0001")).thenReturn(Optional.empty());

        assertThrows(java.util.NoSuchElementException.class,
                () -> proveedorService.getProveedor("PROV0001"));
    }

    @Test
    void debeListarProveedores() {
        Pageable pageable = PageRequest.of(0, 10);
        when(proveedorRepository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(proveedor)));

        Page<ProveedorDto> page = proveedorService.getProveedores(
                new ProveedorSearchRequest(null, null, null, null),
                pageable
        );

        assertEquals(1L, page.getTotalElements());
        assertEquals("PROV0001", page.getContent().get(0).codigo());
    }

    @Test
    void debeCrearProveedor() {
        ProveedorCreateRequest request = new ProveedorCreateRequest(
                "20546612345",
                "Proveedor Nuevo",
                "nuevo@test.com",
                "999888777",
                "Observaciones"
        );
        when(proveedorRepository.findTopByOrderByIdDesc()).thenReturn(Optional.of(proveedor));
        when(proveedorRepository.save(any(Proveedor.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProveedorDto dto = proveedorService.createProveedor(request);

        assertEquals("PROV0002", dto.codigo());
        assertTrue(dto.enabled());
        verify(proveedorValidator).validate(request);
    }

    @Test
    void debeActualizarProveedor() {
        ProveedorUpdateRequest request = new ProveedorUpdateRequest(
                "20546612345",
                "Proveedor Actualizado",
                null,
                null,
                null,
                false
        );
        when(proveedorRepository.findByCodigo("PROV0001")).thenReturn(Optional.of(proveedor));
        when(proveedorRepository.save(any(Proveedor.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProveedorDto dto = proveedorService.updateProveedor("PROV0001", request);

        assertEquals("Proveedor Actualizado", dto.nombre());
        assertFalse(dto.enabled());
        verify(proveedorUpdateValidator).validate(1L, request);
    }

    @Test
    void debeHabilitarYDeshabilitarProveedor() {
        when(proveedorRepository.findByCodigo("PROV0001")).thenReturn(Optional.of(proveedor));
        when(proveedorRepository.save(any(Proveedor.class))).thenAnswer(invocation -> invocation.getArgument(0));

        proveedorService.disableProveedor("PROV0001");
        assertFalse(proveedor.isEnabled());

        when(proveedorRepository.findByCodigo("PROV0001")).thenReturn(Optional.of(proveedor));
        proveedorService.enableProveedor("PROV0001");
        assertTrue(proveedor.isEnabled());
    }

    @Test
    void debeExportarProveedoresAExcel() throws Exception {
        when(proveedorRepository.findAll(any(Specification.class))).thenReturn(List.of(proveedor));

        byte[] bytes = proveedorService.exportProveedoresToExcel(new ProveedorSearchRequest(null, null, null, null));

        try (Workbook workbook = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            Sheet sheet = workbook.getSheet("Proveedores");
            Row header = sheet.getRow(0);
            Row data = sheet.getRow(1);

            assertEquals("Codigo", header.getCell(1).getStringCellValue());
            assertEquals("PROV0001", data.getCell(1).getStringCellValue());
            assertEquals("Proveedor Uno", data.getCell(3).getStringCellValue());
        }
    }
}
