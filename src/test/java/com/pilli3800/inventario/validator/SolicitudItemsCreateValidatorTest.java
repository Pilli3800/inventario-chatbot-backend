package com.pilli3800.inventario.validator;

import com.pilli3800.inventario.data.dto.request.solicituditems.SolicitudItemsCreateRequest;
import com.pilli3800.inventario.data.dto.request.solicituditems.SolicitudItemsDetalleRequest;
import com.pilli3800.inventario.data.models.item.Item;
import com.pilli3800.inventario.exception.ValidationException;
import com.pilli3800.inventario.repository.ItemRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SolicitudItemsCreateValidatorTest {

    private final ItemRepository itemRepository = mock(ItemRepository.class);
    private final SolicitudItemsCreateValidator validator =
            new SolicitudItemsCreateValidator(itemRepository);

    @AfterEach
    void limpiarContexto() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void debeAceptarSolicitudValida() {
        autenticar();
        when(itemRepository.findByCodigoItem("ITM001")).thenReturn(Optional.of(itemActivo()));

        assertDoesNotThrow(() -> validator.validate(request(List.of(
                new SolicitudItemsDetalleRequest("ITM001", 2L)
        ))));
    }

    @Test
    void debeRechazarCabeceraIncompletaYSinAutenticacion() {
        ValidationException exception = assertThrows(ValidationException.class, () ->
                validator.validate(new SolicitudItemsCreateRequest(
                        "",
                        "",
                        "Obs",
                        List.of()
                )));

        assertEquals(List.of(
                "El codigo de cuadrilla es obligatorio",
                "El codigo de servicio origen es obligatorio",
                "La solicitud debe tener al menos un item",
                "Usuario no autenticado"
        ), exception.getErrors());
    }

    @Test
    void debeRechazarItemsDuplicados() {
        autenticar();
        when(itemRepository.findByCodigoItem("ITM001")).thenReturn(Optional.of(itemActivo()));

        ValidationException exception = assertThrows(ValidationException.class, () ->
                validator.validate(request(List.of(
                        new SolicitudItemsDetalleRequest("ITM001", 1L),
                        new SolicitudItemsDetalleRequest("ITM001", 2L)
                ))));

        assertEquals(List.of("No se permiten items duplicados en la solicitud"), exception.getErrors());
    }

    @Test
    void debeRechazarDetalleNulo() {
        autenticar();

        ValidationException exception = assertThrows(ValidationException.class, () ->
                validator.validate(request(Collections.singletonList(null))));

        assertEquals(List.of("Los items de la solicitud no son validos"), exception.getErrors());
    }

    @Test
    void debeRechazarCodigoItemVacio() {
        autenticar();

        ValidationException exception = assertThrows(ValidationException.class, () ->
                validator.validate(request(List.of(
                        new SolicitudItemsDetalleRequest("", 1L)
                ))));

        assertEquals(List.of("El codigo de item es obligatorio"), exception.getErrors());
    }

    @Test
    void debeRechazarCantidadInvalida() {
        autenticar();
        when(itemRepository.findByCodigoItem("ITM001")).thenReturn(Optional.of(itemActivo()));

        ValidationException exception = assertThrows(ValidationException.class, () ->
                validator.validate(request(List.of(
                        new SolicitudItemsDetalleRequest("ITM001", 0L)
                ))));

        assertEquals(List.of("La cantidad debe ser mayor a 0 para el item: ITM001"), exception.getErrors());
    }

    @Test
    void debeRechazarItemInexistente() {
        autenticar();
        when(itemRepository.findByCodigoItem("ITM001")).thenReturn(Optional.empty());

        ValidationException exception = assertThrows(ValidationException.class, () ->
                validator.validate(request(List.of(
                        new SolicitudItemsDetalleRequest("ITM001", 1L)
                ))));

        assertEquals(List.of("El item no existe: ITM001"), exception.getErrors());
    }

    @Test
    void debeRechazarItemDesactivado() {
        autenticar();
        Item item = itemActivo();
        item.setEnabled(false);
        when(itemRepository.findByCodigoItem("ITM001")).thenReturn(Optional.of(item));

        ValidationException exception = assertThrows(ValidationException.class, () ->
                validator.validate(request(List.of(
                        new SolicitudItemsDetalleRequest("ITM001", 1L)
                ))));

        assertEquals(List.of("El item esta desactivado: ITM001"), exception.getErrors());
    }

    private void autenticar() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("user", "pass", List.of())
        );
    }

    private SolicitudItemsCreateRequest request(List<SolicitudItemsDetalleRequest> detalles) {
        return new SolicitudItemsCreateRequest("CUAD01", "SERV01", "Obs", detalles);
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
