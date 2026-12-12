package com.pilli3800.inventario.validator;

import com.pilli3800.inventario.data.dto.request.FacturaCompraCreateRequest;
import com.pilli3800.inventario.data.models.Proveedor;
import com.pilli3800.inventario.exception.ValidationException;
import com.pilli3800.inventario.repository.FacturaCompraRepository;
import com.pilli3800.inventario.repository.ProveedorRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FacturaCompraValidatorTest {

    @Mock
    private ProveedorRepository proveedorRepository;
    @Mock
    private FacturaCompraRepository facturaCompraRepository;

    @InjectMocks
    private FacturaCompraValidator validator;

    @Test
    void debeAceptarFacturaCompletaValida() {
        Proveedor proveedor = proveedorActivo();
        when(proveedorRepository.findByCodigo("PROV0001")).thenReturn(Optional.of(proveedor));
        when(facturaCompraRepository.existsByProveedorAndNumeroFactura(
                proveedor,
                "20123456743-F001-000123"
        )).thenReturn(false);

        assertDoesNotThrow(() -> validator.validateCreate(request(
                "PROV0001",
                "20123456743-F001-000123",
                null,
                null
        )));
    }

    @Test
    void debeAceptarFacturaConSerieYCorrelativo() {
        Proveedor proveedor = proveedorActivo();
        when(proveedorRepository.findByCodigo("PROV0001")).thenReturn(Optional.of(proveedor));
        when(facturaCompraRepository.existsByProveedorAndSerieAndCorrelativo(
                proveedor,
                "F001",
                "000123"
        )).thenReturn(false);

        assertDoesNotThrow(() -> validator.validateCreate(request(
                "PROV0001",
                null,
                "F001",
                "000123"
        )));
    }

    @Test
    void debeRechazarProveedorInexistente() {
        when(proveedorRepository.findByCodigo("PROV0001")).thenReturn(Optional.empty());

        ValidationException exception = assertThrows(ValidationException.class, () ->
                validator.validateCreate(request("PROV0001", "20123456743-F001-000123", null, null)));

        assertEquals(List.of("El proveedor no existe"), exception.getErrors());
    }

    @Test
    void debeRechazarProveedorDesactivado() {
        Proveedor proveedor = proveedorActivo();
        proveedor.setEnabled(false);
        when(proveedorRepository.findByCodigo("PROV0001")).thenReturn(Optional.of(proveedor));

        ValidationException exception = assertThrows(ValidationException.class, () ->
                validator.validateCreate(request("PROV0001", "20123456743-F001-000123", null, null)));

        assertEquals(List.of("El proveedor esta desactivado"), exception.getErrors());
    }

    @Test
    void debeRechazarProveedorConRucInvalido() {
        Proveedor proveedor = proveedorActivo();
        proveedor.setRuc("123");
        when(proveedorRepository.findByCodigo("PROV0001")).thenReturn(Optional.of(proveedor));

        ValidationException exception = assertThrows(ValidationException.class, () ->
                validator.validateCreate(request("PROV0001", null, "F001", "000123")));

        assertEquals(List.of("El proveedor tiene RUC invalido"), exception.getErrors());
    }

    @Test
    void debeRechazarFacturaSinFormatoDeEnvio() {
        when(proveedorRepository.findByCodigo("PROV0001")).thenReturn(Optional.of(proveedorActivo()));

        ValidationException exception = assertThrows(ValidationException.class, () ->
                validator.validateCreate(request("PROV0001", null, null, null)));

        assertEquals(List.of("Debe enviar numeroFactura o serie+correlativo"), exception.getErrors());
    }

    @Test
    void debeRechazarFacturaCompletaInvalida() {
        Proveedor proveedor = proveedorActivo();
        when(proveedorRepository.findByCodigo("PROV0001")).thenReturn(Optional.of(proveedor));

        ValidationException exception = assertThrows(ValidationException.class, () ->
                validator.validateCreate(request("PROV0001", "123", null, null)));

        assertEquals(List.of(
                "El numero de factura tiene formato invalido"
        ), exception.getErrors());
    }

    @Test
    void debeRechazarSerieYCorrelativoInvalidos() {
        Proveedor proveedor = proveedorActivo();
        when(proveedorRepository.findByCodigo("PROV0001")).thenReturn(Optional.of(proveedor));

        ValidationException exception = assertThrows(ValidationException.class, () ->
                validator.validateCreate(request("PROV0001", null, "F@01", "ABC")));

        assertEquals(List.of(
                "La serie tiene formato invalido",
                "El correlativo tiene formato invalido"
        ), exception.getErrors());
    }

    @Test
    void debeRechazarFacturaCompletaDuplicada() {
        Proveedor proveedor = proveedorActivo();
        when(proveedorRepository.findByCodigo("PROV0001")).thenReturn(Optional.of(proveedor));
        when(facturaCompraRepository.existsByProveedorAndNumeroFactura(
                proveedor,
                "20123456743-F001-000123"
        )).thenReturn(true);

        ValidationException exception = assertThrows(ValidationException.class, () ->
                validator.validateCreate(request("PROV0001", "20123456743-F001-000123", null, null)));

        assertEquals(List.of("La factura ya existe para este proveedor"), exception.getErrors());
    }

    @Test
    void debeRechazarFacturaConSerieYCorrelativoDuplicada() {
        Proveedor proveedor = proveedorActivo();
        when(proveedorRepository.findByCodigo("PROV0001")).thenReturn(Optional.of(proveedor));
        when(facturaCompraRepository.existsByProveedorAndSerieAndCorrelativo(
                proveedor,
                "F001",
                "000123"
        )).thenReturn(true);

        ValidationException exception = assertThrows(ValidationException.class, () ->
                validator.validateCreate(request("PROV0001", null, "F001", "000123")));

        assertEquals(List.of("La factura ya existe para este proveedor"), exception.getErrors());
    }

    private FacturaCompraCreateRequest request(
            String codigoProveedor,
            String numeroFactura,
            String serie,
            String correlativo
    ) {
        return new FacturaCompraCreateRequest(
                codigoProveedor,
                numeroFactura,
                serie,
                correlativo,
                LocalDate.of(2025, 1, 10),
                "Obs"
        );
    }

    private Proveedor proveedorActivo() {
        Proveedor proveedor = new Proveedor();
        proveedor.setId(1L);
        proveedor.setCodigo("PROV0001");
        proveedor.setRuc("20123456743");
        proveedor.setNombre("Proveedor");
        proveedor.setEnabled(true);
        return proveedor;
    }
}
