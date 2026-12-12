package com.pilli3800.inventario.validator;

import com.pilli3800.inventario.data.dto.request.servicios.ServicioCreateRequest;
import com.pilli3800.inventario.exception.ValidationException;
import com.pilli3800.inventario.repository.ServicioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ServicioValidatorTest {

    @Mock
    private ServicioRepository servicioRepository;

    @InjectMocks
    private ServicioValidator servicioValidator;

    @Test
    void debeAceptarServicioValido() {
        when(servicioRepository.existsByCodigo("SERV01")).thenReturn(false);

        servicioValidator.validateCreate(new ServicioCreateRequest("SERV01", "Mantenimiento", "Desc"));
    }

    @Test
    void debeRechazarServicioInvalido() {
        when(servicioRepository.existsByCodigo("SERV01")).thenReturn(true);
        ServicioCreateRequest request = new ServicioCreateRequest("SERV01", "", "Desc");

        ValidationException exception = assertThrows(ValidationException.class, () -> servicioValidator.validateCreate(request));

        assertEquals(
                java.util.List.of("El código del servicio ya existe", "El nombre es obligatorio"),
                exception.getErrors()
        );
    }
}
