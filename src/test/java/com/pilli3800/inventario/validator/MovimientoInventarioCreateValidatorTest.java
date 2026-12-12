package com.pilli3800.inventario.validator;

import com.pilli3800.inventario.data.dto.request.movimientos.MovimientoInventarioCreateRequest;
import com.pilli3800.inventario.data.models.enums.TipoMovimiento;
import com.pilli3800.inventario.data.models.item.Item;
import com.pilli3800.inventario.exception.ValidationException;
import com.pilli3800.inventario.repository.ItemRepository;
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
class MovimientoInventarioCreateValidatorTest {

    private final ItemRepository itemRepository = mock(ItemRepository.class);
    private final MovimientoInventarioCreateValidator validator =
            new MovimientoInventarioCreateValidator(itemRepository);

    @AfterEach
    void limpiarContexto() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void debeAceptarEntradaValida() {
        autenticar();
        when(itemRepository.findByCodigoItem("ITM001")).thenReturn(Optional.of(itemActivo()));

        assertDoesNotThrow(() -> validator.validate(request(
                TipoMovimiento.ENTRADA,
                "ITM001",
                null,
                "SD01",
                null,
                null,
                null,
                null,
                null,
                2L,
                "Obs",
                null
        )));
    }

    @Test
    void debeRechazarSalidaSinItemYSinAutenticacion() {
        when(itemRepository.findByCodigoItem("NOEXISTE")).thenReturn(Optional.empty());

        ValidationException exception = assertThrows(ValidationException.class, () ->
                validator.validate(request(
                        TipoMovimiento.SALIDA,
                        "no existe",
                        "SE01",
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        0L,
                        "Obs",
                        null
                )));

        assertEquals(List.of(
                "La cantidad debe ser mayor a cero",
                "El item no existe",
                "Usuario no autenticado",
                "La salida debe estar asociada a una cuadrilla"
        ), exception.getErrors());
    }

    @Test
    void debeRechazarTipoYCantidadNulos() {
        ValidationException exception = assertThrows(ValidationException.class, () ->
                validator.validate(request(
                        null,
                        "ITM001",
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        "Obs",
                        null
                )));

        assertEquals(List.of(
                "El tipo de movimiento es obligatorio",
                "La cantidad es obligatoria",
                "El item no existe",
                "Usuario no autenticado"
        ), exception.getErrors());
    }

    @Test
    void debeRechazarTransferenciaSinSedes() {
        autenticar();
        when(itemRepository.findByCodigoItem("ITM001")).thenReturn(Optional.of(itemActivo()));

        ValidationException exception = assertThrows(ValidationException.class, () ->
                validator.validate(request(
                        TipoMovimiento.TRANSFERENCIA,
                        "ITM001",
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

        assertEquals(List.of(
                "La transferencia debe indicar sede origen",
                "La transferencia debe indicar sede destino"
        ), exception.getErrors());
    }

    @Test
    void debeRechazarTransferenciaServicioSinOrigenYSinServicio() {
        autenticar();
        when(itemRepository.findByCodigoItem("ITM001")).thenReturn(Optional.of(itemActivo()));

        ValidationException exception = assertThrows(ValidationException.class, () ->
                validator.validate(request(
                        TipoMovimiento.TRANSFERENCIA_SERVICIO,
                        "ITM001",
                        null,
                        "SD01",
                        null,
                        null,
                        null,
                        null,
                        null,
                        1L,
                        "Obs",
                        null
                )));

        assertEquals(List.of(
                "La transferencia a servicio debe indicar sede origen",
                "La transferencia a servicio debe indicar servicio destino",
                "La transferencia a servicio no debe indicar sede destino"
        ), exception.getErrors());
    }

    @Test
    void debeAceptarTransferenciaServicioValida() {
        autenticar();
        when(itemRepository.findByCodigoItem("ITM001")).thenReturn(Optional.of(itemActivo()));

        assertDoesNotThrow(() -> validator.validate(request(
                TipoMovimiento.TRANSFERENCIA_SERVICIO,
                "ITM001",
                "SE01",
                null,
                "SERV01",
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
    void debeRechazarRetornoASedeSinServicioYSinDestino() {
        autenticar();
        when(itemRepository.findByCodigoItem("ITM001")).thenReturn(Optional.of(itemActivo()));

        ValidationException exception = assertThrows(ValidationException.class, () ->
                validator.validate(request(
                        TipoMovimiento.RETORNO_A_SEDE,
                        "ITM001",
                        null,
                        "SD01",
                        null,
                        null,
                        null,
                        null,
                        null,
                        1L,
                        "Obs",
                        "CUAD01"
                )));

        assertEquals(List.of(
                "El retorno a sede debe indicar servicio origen",
                "El retorno a sede no debe indicar cuadrilla"
        ), exception.getErrors());
    }

    @Test
    void debeRechazarAjusteConCantidadCero() {
        autenticar();
        when(itemRepository.findByCodigoItem("ITM001")).thenReturn(Optional.of(itemActivo()));

        ValidationException exception = assertThrows(ValidationException.class, () ->
                validator.validate(request(
                        TipoMovimiento.AJUSTE,
                        "ITM001",
                        null,
                        "SD01",
                        null,
                        null,
                        null,
                        null,
                        null,
                        0L,
                        "Obs",
                        null
                )));

        assertEquals(List.of("La cantidad del ajuste debe ser distinta de cero"), exception.getErrors());
    }

    @Test
    void debeRechazarAjusteSinUbicacionNiObservacion() {
        autenticar();
        when(itemRepository.findByCodigoItem("ITM001")).thenReturn(Optional.of(itemActivo()));

        ValidationException exception = assertThrows(ValidationException.class, () ->
                validator.validate(request(
                        TipoMovimiento.AJUSTE,
                        "ITM001",
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        2L,
                        " ",
                        null
                )));

        assertEquals(List.of(
                "El ajuste debe indicar una sede o un servicio, pero no ambos",
                "El ajuste debe indicar observaciones"
        ), exception.getErrors());
    }

    private void autenticar() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("user", "pass", List.of())
        );
    }

    private MovimientoInventarioCreateRequest request(
            TipoMovimiento tipoMovimiento,
            String codigoItem,
            String sedeOrigenCodigo,
            String sedeDestinoCodigo,
            String codigoServicio,
            String codigoProveedor,
            String numeroFactura,
            String serieFactura,
            String correlativoFactura,
            Long cantidad,
            String observaciones,
            String codigoCuadrilla
    ) {
        return new MovimientoInventarioCreateRequest(
                tipoMovimiento,
                codigoItem,
                sedeOrigenCodigo,
                sedeDestinoCodigo,
                codigoServicio,
                codigoProveedor,
                numeroFactura,
                serieFactura,
                correlativoFactura,
                LocalDate.of(2025, 1, 10),
                cantidad,
                observaciones,
                codigoCuadrilla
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
}
