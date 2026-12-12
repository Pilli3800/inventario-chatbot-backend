package com.pilli3800.inventario.controller;

import com.pilli3800.inventario.data.dto.request.conteofisico.ConteoFisicoSearchRequest;
import com.pilli3800.inventario.data.dto.request.solicituditems.SolicitudItemsSearchRequest;
import com.pilli3800.inventario.data.models.enums.EstadoSolicitudItems;
import com.pilli3800.inventario.data.models.enums.TipoInventarioConteo;
import com.pilli3800.inventario.service.ConteoFisicoService;
import com.pilli3800.inventario.service.SolicitudItemsService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ControllerSortCoverageTest {

    @Mock private ConteoFisicoService conteoFisicoService;
    @Mock private SolicitudItemsService solicitudItemsService;

    @Test
    void conteoFisicoControllerAjustaOrden() {
        ConteoFisicoController controller = new ConteoFisicoController(conteoFisicoService);
        when(conteoFisicoService.getConteos(any(ConteoFisicoSearchRequest.class), any()))
                .thenReturn(Page.empty());

        controller.getConteos(
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2025, 1, 31),
                null,
                TipoInventarioConteo.SEDE,
                "se01",
                PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "fechaConteo"))
        );

        var captor = org.mockito.ArgumentCaptor.forClass(org.springframework.data.domain.Pageable.class);
        verify(conteoFisicoService).getConteos(any(ConteoFisicoSearchRequest.class), captor.capture());
        assertEquals("fechaConteo", captor.getValue().getSort().iterator().next().getProperty());
    }

    @Test
    void solicitudItemsControllerAjustaOrden() {
        SolicitudItemsController controller = new SolicitudItemsController(solicitudItemsService);
        when(solicitudItemsService.getSolicitudes(any(SolicitudItemsSearchRequest.class), any()))
                .thenReturn(Page.empty());

        controller.getSolicitudes(
                "CUAD01",
                "USER01",
                "SERV01",
                EstadoSolicitudItems.PENDIENTE,
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2025, 1, 31),
                PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "fechaSolicitud"))
        );

        var captor = org.mockito.ArgumentCaptor.forClass(org.springframework.data.domain.Pageable.class);
        verify(solicitudItemsService).getSolicitudes(any(SolicitudItemsSearchRequest.class), captor.capture());
        assertEquals("fcCreacion", captor.getValue().getSort().iterator().next().getProperty());
    }
}
