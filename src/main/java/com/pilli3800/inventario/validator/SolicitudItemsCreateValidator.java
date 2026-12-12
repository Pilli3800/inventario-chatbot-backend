package com.pilli3800.inventario.validator;

import com.pilli3800.inventario.data.dto.request.solicituditems.SolicitudItemsCreateRequest;
import com.pilli3800.inventario.data.dto.request.solicituditems.SolicitudItemsDetalleRequest;
import com.pilli3800.inventario.data.models.item.Item;
import com.pilli3800.inventario.exception.ValidationException;
import com.pilli3800.inventario.repository.ItemRepository;
import com.pilli3800.inventario.util.TextNormalizer;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@RequiredArgsConstructor
public class SolicitudItemsCreateValidator {

    private final ItemRepository itemRepository;

    public void validate(SolicitudItemsCreateRequest request) {
        List<String> errors = new ArrayList<>();

        validarCabecera(request, errors);
        validarDetalles(request, errors);
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (!esAutenticado(auth)) {
            errors.add("Usuario no autenticado");
        }

        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }

    private void validarCabecera(SolicitudItemsCreateRequest request, List<String> errors) {
        if (request.codigoCuadrilla() == null || request.codigoCuadrilla().isBlank()) {
            errors.add("El codigo de cuadrilla es obligatorio");
        }

        if (request.servicioOrigenCodigo() == null || request.servicioOrigenCodigo().isBlank()) {
            errors.add("El codigo de servicio origen es obligatorio");
        }

        if (request.detalles() == null || request.detalles().isEmpty()) {
            errors.add("La solicitud debe tener al menos un item");
        }
    }

    private void validarDetalles(SolicitudItemsCreateRequest request, List<String> errors) {
        if (request.detalles() == null || request.detalles().isEmpty()) {
            return;
        }

        Set<String> codigos = new HashSet<>();
        for (SolicitudItemsDetalleRequest itemRequest : request.detalles()) {
            validarDetalle(itemRequest, codigos, errors);
        }
    }

    private void validarDetalle(
            SolicitudItemsDetalleRequest itemRequest,
            Set<String> codigos,
            List<String> errors
    ) {
        if (itemRequest == null) {
            errors.add("Los items de la solicitud no son validos");
            return;
        }

        if (itemRequest.codigoItem() == null || itemRequest.codigoItem().isBlank()) {
            errors.add("El codigo de item es obligatorio");
            return;
        }

        String codigoBusqueda = TextNormalizer.normalizeCode(itemRequest.codigoItem());
        if (!codigos.add(codigoBusqueda)) {
            errors.add("No se permiten items duplicados en la solicitud");
            return;
        }

        if (itemRequest.cantidad() == null || itemRequest.cantidad() <= 0) {
            errors.add("La cantidad debe ser mayor a 0 para el item: " + codigoBusqueda);
            return;
        }

        Item item = itemRepository.findByCodigoItem(codigoBusqueda).orElse(null);
        if (item == null) {
            errors.add("El item no existe: " + codigoBusqueda);
        } else if (!item.isEnabled()) {
            errors.add("El item esta desactivado: " + codigoBusqueda);
        }
    }

    private boolean esAutenticado(Authentication auth) {
        return auth != null && auth.isAuthenticated();
    }
}
