package com.pilli3800.inventario.validator;

import com.pilli3800.inventario.data.dto.request.movimientos.MovimientoCompraCreateRequest;
import com.pilli3800.inventario.data.models.Proveedor;
import com.pilli3800.inventario.data.models.item.Item;
import com.pilli3800.inventario.exception.ValidationException;
import com.pilli3800.inventario.repository.ItemRepository;
import com.pilli3800.inventario.repository.ProveedorRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MovimientoCompraCreateValidatorTest {

    private final ItemRepository itemRepository = mock(ItemRepository.class);
    private final ProveedorRepository proveedorRepository = mock(ProveedorRepository.class);
    private final MovimientoCompraCreateValidator validator =
            new MovimientoCompraCreateValidator(itemRepository, proveedorRepository);

    @AfterEach
    void limpiarContexto() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void debeAceptarCompraConNumeroCompleto() {
        autenticar();
        when(itemRepository.findByCodigoItem("ITM001")).thenReturn(Optional.of(itemActivo()));
        when(proveedorRepository.findByCodigo("PROV0001")).thenReturn(Optional.of(proveedorActivo()));

        assertDoesNotThrow(() -> validator.validate(request(
                "ITM001",
                "SD01",
                "PROV0001",
                "20123456743-F001-000123",
                null,
                null,
                5L,
                "Obs"
        )));
    }

    @Test
    void debeAceptarCompraConSerieYCorrelativo() {
        autenticar();
        when(itemRepository.findByCodigoItem("ITM001")).thenReturn(Optional.of(itemActivo()));
        when(proveedorRepository.findByCodigo("PROV0001")).thenReturn(Optional.of(proveedorActivo()));

        assertDoesNotThrow(() -> validator.validate(request(
                "ITM001",
                "SD01",
                "PROV0001",
                null,
                "F001",
                "000123",
                5L,
                "Obs"
        )));
    }

    @Test
    void debeRechazarCompraSinItemProveedorNiAutenticacion() {
        when(itemRepository.findByCodigoItem("NOEXISTE")).thenReturn(Optional.empty());
        when(proveedorRepository.findByCodigo("NOPROV")).thenReturn(Optional.empty());

        ValidationException exception = assertThrows(ValidationException.class, () ->
                validator.validate(request(
                        "no existe",
                        "",
                        "no prov",
                        null,
                        null,
                        null,
                        0L,
                        "Obs"
                )));

        assertEquals(List.of(
                "La cantidad debe ser mayor a cero",
                "La compra debe indicar sede destino",
                "El item no existe",
                "El proveedor no existe",
                "Debe enviar numeroFactura o serieFactura+correlativoFactura",
                "Usuario no autenticado"
        ), exception.getErrors());
    }

    @Test
    void debeRechazarCantidadNula() {
        autenticar();
        when(itemRepository.findByCodigoItem("ITM001")).thenReturn(Optional.of(itemActivo()));
        when(proveedorRepository.findByCodigo("PROV0001")).thenReturn(Optional.of(proveedorActivo()));

        ValidationException exception = assertThrows(ValidationException.class, () ->
                validator.validate(request(
                        "ITM001",
                        "SD01",
                        "PROV0001",
                        "20123456743-F001-000123",
                        null,
                        null,
                        null,
                        "Obs"
                )));

        assertEquals(List.of("La cantidad debe ser mayor a cero"), exception.getErrors());
    }

    @Test
    void debeRechazarProveedorDesactivado() {
        autenticar();
        when(itemRepository.findByCodigoItem("ITM001")).thenReturn(Optional.of(itemActivo()));
        Proveedor proveedor = proveedorActivo();
        proveedor.setEnabled(false);
        when(proveedorRepository.findByCodigo("PROV0001")).thenReturn(Optional.of(proveedor));

        ValidationException exception = assertThrows(ValidationException.class, () ->
                validator.validate(request(
                        "ITM001",
                        "SD01",
                        "PROV0001",
                        "20123456743-F001-000123",
                        null,
                        null,
                        5L,
                        "Obs"
                )));

        assertEquals(List.of("El proveedor esta desactivado"), exception.getErrors());
    }

    @Test
    void debeRechazarProveedorConRucInvalido() {
        autenticar();
        when(itemRepository.findByCodigoItem("ITM001")).thenReturn(Optional.of(itemActivo()));
        Proveedor proveedor = proveedorActivo();
        proveedor.setRuc("123");
        when(proveedorRepository.findByCodigo("PROV0001")).thenReturn(Optional.of(proveedor));

        ValidationException exception = assertThrows(ValidationException.class, () ->
                validator.validate(request(
                        "ITM001",
                        "SD01",
                        "PROV0001",
                        null,
                        "F001",
                        "000123",
                        5L,
                        "Obs"
                )));

        assertEquals(List.of("El proveedor tiene RUC invalido"), exception.getErrors());
    }

    @Test
    void debeRechazarNumeroFacturaInvalido() {
        autenticar();
        when(itemRepository.findByCodigoItem("ITM001")).thenReturn(Optional.of(itemActivo()));
        when(proveedorRepository.findByCodigo("PROV0001")).thenReturn(Optional.of(proveedorActivo()));

        ValidationException exception = assertThrows(ValidationException.class, () ->
                validator.validate(request(
                        "ITM001",
                        "SD01",
                        "PROV0001",
                        "123",
                        null,
                        null,
                        5L,
                        "Obs"
                )));

        assertEquals(List.of(
                "El numero de factura tiene formato invalido",
                "El numero de factura no corresponde al proveedor"
        ), exception.getErrors());
    }

    @Test
    void debeRechazarSerieYCorrelativoInvalido() {
        autenticar();
        when(itemRepository.findByCodigoItem("ITM001")).thenReturn(Optional.of(itemActivo()));
        when(proveedorRepository.findByCodigo("PROV0001")).thenReturn(Optional.of(proveedorActivo()));

        ValidationException exception = assertThrows(ValidationException.class, () ->
                validator.validate(request(
                        "ITM001",
                        "SD01",
                        "PROV0001",
                        null,
                        "F@01",
                        "ABC",
                        5L,
                        "Obs"
                )));

        assertEquals(List.of(
                "La serie de factura tiene formato invalido",
                "El correlativo de factura tiene formato invalido"
        ), exception.getErrors());
    }

    private void autenticar() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("user", "pass", List.of())
        );
    }

    private MovimientoCompraCreateRequest request(
            String codigoItem,
            String sedeDestinoCodigo,
            String codigoProveedor,
            String numeroFactura,
            String serieFactura,
            String correlativoFactura,
            Long cantidad,
            String observaciones
    ) {
        return new MovimientoCompraCreateRequest(
                codigoItem,
                sedeDestinoCodigo,
                codigoProveedor,
                numeroFactura,
                serieFactura,
                correlativoFactura,
                LocalDate.of(2025, 1, 10),
                cantidad,
                observaciones
        );
    }

    private Item itemActivo() {
        Item item = new Item();
        item.setId(1L);
        item.setCodigoItem("ITM001");
        item.setNombre("Item Uno");
        item.setEnabled(true);
        return item;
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
