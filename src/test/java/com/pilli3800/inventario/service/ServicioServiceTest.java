package com.pilli3800.inventario.service;

import com.pilli3800.inventario.data.dto.request.servicios.ServicioCreateRequest;
import com.pilli3800.inventario.data.dto.request.servicios.ServicioUpdateRequest;
import com.pilli3800.inventario.data.models.Servicio;
import com.pilli3800.inventario.repository.ServicioRepository;
import com.pilli3800.inventario.validator.ServicioUpdateValidator;
import com.pilli3800.inventario.validator.ServicioValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ServicioServiceTest {

    @Mock
    private ServicioRepository servicioRepository;

    @Mock
    private ServicioValidator servicioValidator;

    @Mock
    private ServicioUpdateValidator servicioUpdateValidator;

    @InjectMocks
    private ServicioService servicioService;

    private Servicio servicio;

    @BeforeEach
    void setUp() {
        servicio = new Servicio();
        servicio.setId(1L);
        servicio.setCodigo("SERV01");
        servicio.setNombre("Servicio 1");
        servicio.setDescripcion("Descripcion");
        servicio.setEnabled(true);
    }

    @Test
    void debeObtenerServicio() {
        when(servicioRepository.findByCodigo("SERV01")).thenReturn(Optional.of(servicio));

        var dto = servicioService.getServicio("SERV01");

        assertEquals("SERV01", dto.codigo());
        assertEquals("Servicio 1", dto.nombre());
    }

    @Test
    void debeFallarSiNoExisteServicio() {
        when(servicioRepository.findByCodigo("SERV01")).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> servicioService.getServicio("SERV01"));
        assertEquals("Servicio no encontrado", exception.getMessage());
    }

    @Test
    void debeCrearServicio() {
        when(servicioRepository.save(any(Servicio.class))).thenAnswer(invocation -> invocation.getArgument(0));
        var request = new ServicioCreateRequest("SERV02", "Servicio 2", "Desc");

        var dto = servicioService.createServicio(request);

        assertEquals("SERV02", dto.codigo());
        assertEquals("Servicio 2", dto.nombre());
        assertTrue(dto.enabled());
        verify(servicioValidator).validateCreate(request);
    }

    @Test
    void debeActualizarServicio() {
        when(servicioRepository.findByCodigo("SERV01")).thenReturn(Optional.of(servicio));
        var request = new ServicioUpdateRequest("Nuevo nombre", null, false);

        var dto = servicioService.updateServicio("SERV01", request);

        assertEquals("Nuevo nombre", dto.nombre());
        assertFalse(dto.enabled());
        verify(servicioUpdateValidator).validate("SERV01");
    }

    @Test
    void debeActivarYDesactivarServicio() {
        when(servicioRepository.findByCodigo("SERV01")).thenReturn(Optional.of(servicio));
        when(servicioRepository.save(any(Servicio.class))).thenAnswer(invocation -> invocation.getArgument(0));

        servicioService.disableServicio("SERV01");
        assertFalse(servicio.isEnabled());

        when(servicioRepository.findByCodigo("SERV01")).thenReturn(Optional.of(servicio));
        servicioService.enableServicio("SERV01");
        assertTrue(servicio.isEnabled());
    }
}
