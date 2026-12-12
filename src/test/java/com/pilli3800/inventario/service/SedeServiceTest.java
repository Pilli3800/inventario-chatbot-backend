package com.pilli3800.inventario.service;

import com.pilli3800.inventario.data.dto.request.SedeUpdateRequest;
import com.pilli3800.inventario.data.models.Sede;
import com.pilli3800.inventario.repository.SedeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SedeServiceTest {

    @Mock
    private SedeRepository sedeRepository;

    @InjectMocks
    private SedeService sedeService;

    private Sede sede;

    @BeforeEach
    void setUp() {
        sede = new Sede();
        sede.setId(1L);
        sede.setCodigo("SE");
        sede.setNombre("Sede 1");
        sede.setDescripcion("Descripcion");
        sede.setEnabled(true);
    }

    @Test
    void debeListarSedes() {
        when(sedeRepository.findAll()).thenReturn(List.of(sede));

        var sedes = sedeService.getSedes();

        assertEquals(1, sedes.size());
        assertEquals("SE", sedes.get(0).codigo());
    }

    @Test
    void debeObtenerSede() {
        when(sedeRepository.findByCodigo("SE")).thenReturn(Optional.of(sede));

        var dto = sedeService.getSede("SE");

        assertEquals("Sede 1", dto.nombre());
    }

    @Test
    void debeFallarSiNoExisteSede() {
        when(sedeRepository.findByCodigo("SE")).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> sedeService.getSede("SE"));
        assertEquals("Sede no encontrada", exception.getMessage());
    }

    @Test
    void debeListarSedesActivas() {
        when(sedeRepository.findAllByEnabledTrue()).thenReturn(List.of(sede));

        var sedes = sedeService.getSedesAtivas();

        assertEquals(1, sedes.size());
    }

    @Test
    void debeActualizarSede() {
        when(sedeRepository.findByCodigo("SE")).thenReturn(Optional.of(sede));
        when(sedeRepository.save(any(Sede.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var dto = sedeService.updateSede(new SedeUpdateRequest("Sede nueva", "Nueva descripcion"), "SE");

        assertEquals("Sede nueva", dto.nombre());
        assertEquals("Nueva descripcion", dto.descripcion());
    }

    @Test
    void debeActivarYDesactivarSede() {
        when(sedeRepository.findByCodigo("SE")).thenReturn(Optional.of(sede));
        when(sedeRepository.save(any(Sede.class))).thenAnswer(invocation -> invocation.getArgument(0));

        sedeService.disableSede("SE");
        assertFalse(sede.isEnabled());

        when(sedeRepository.findByCodigo("SE")).thenReturn(Optional.of(sede));
        sedeService.enableSede("SE");
        assertTrue(sede.isEnabled());
    }
}
