package com.pilli3800.inventario.service;

import com.pilli3800.inventario.data.dto.response.ia.IaChatDashboardDto;
import com.pilli3800.inventario.data.dto.response.ia.IaChatDashboardFechaDto;
import com.pilli3800.inventario.data.dto.response.ia.IaChatDashboardResumenDto;
import com.pilli3800.inventario.data.dto.response.ia.IaChatDashboardTopUsuarioDto;
import com.pilli3800.inventario.data.models.chat.IaChatMetrica;
import com.pilli3800.inventario.repository.IaChatMetricaRepository;
import com.pilli3800.inventario.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IaChatMetricaServiceTest {

    @Mock
    private IaChatMetricaRepository iaChatMetricaRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private IaChatMetricaService iaChatMetricaService;

    @Test
    void debeRegistrarConsulta() {
        when(iaChatMetricaRepository.save(any(IaChatMetrica.class))).thenAnswer(invocation -> invocation.getArgument(0));

        iaChatMetricaService.registrarConsulta(
                "session-1",
                "user1",
                "mensaje muy largo".repeat(40),
                "respuesta",
                true,
                "error",
                123L
        );

        ArgumentCaptor<IaChatMetrica> captor = ArgumentCaptor.forClass(IaChatMetrica.class);
        verify(iaChatMetricaRepository).save(captor.capture());
        IaChatMetrica metrica = captor.getValue();

        assertEquals("session-1", metrica.getSessionId());
        assertEquals("user1", metrica.getUsuario());
        assertEquals(680, metrica.getLongitudMensaje());
        assertEquals("error", metrica.getMensajeError());
        assertNotNull(metrica.getFechaConsulta());
    }

    @Test
    void debeConstruirDashboard() {
        when(iaChatMetricaRepository.obtenerResumenDashboard(any(), any(), isNull()))
                .thenReturn(new IaChatDashboardResumenDto(10L, 8L, 2L, 5L, 2L));
        when(userRepository.countByEnabledTrue()).thenReturn(4L);
        when(iaChatMetricaRepository.contarConsultas(any(), any(), isNull())).thenReturn(1L, 2L, 3L);
        when(iaChatMetricaRepository.obtenerPromedioTiempoRespuestaMs(any(), any(), isNull())).thenReturn(1234.0);
        when(iaChatMetricaRepository.obtenerPorFechaDashboard(any(), any(), isNull()))
                .thenReturn(List.of(new IaChatDashboardFechaDto(LocalDate.of(2025, 1, 1), 10L, 5L, 2L)));
        when(iaChatMetricaRepository.obtenerTopUsuariosDashboard(any(), any(), isNull()))
                .thenReturn(List.of(new IaChatDashboardTopUsuarioDto("user1", 10L, 5L)));

        IaChatDashboardDto dashboard = iaChatMetricaService.getDashboard(null, null, null);

        assertEquals(10L, dashboard.totalConsultas());
        assertEquals(8L, dashboard.consultasExitosas());
        assertEquals(2L, dashboard.consultasFallidas());
        assertEquals(4L, dashboard.totalUsuariosActivos());
        assertEquals(50.0d, dashboard.porcentajeUsuariosQueUsaronIA());
        assertEquals(1.23d, dashboard.promedioTiempoRespuestaSegundos());
        assertEquals(1L, dashboard.consultasHoy());
        assertEquals(2L, dashboard.consultasUltimos7Dias());
        assertEquals(3L, dashboard.consultasUltimos30Dias());
    }
}
