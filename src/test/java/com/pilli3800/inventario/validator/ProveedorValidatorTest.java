package com.pilli3800.inventario.validator;

import com.pilli3800.inventario.data.dto.request.ProveedorCreateRequest;
import com.pilli3800.inventario.exception.ValidationException;
import com.pilli3800.inventario.repository.ProveedorRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProveedorValidatorTest {

    @Mock
    private ProveedorRepository proveedorRepository;

    @InjectMocks
    private ProveedorValidator proveedorValidator;

    @Test
    void debeAceptarProveedorValidoSinRuc() {
        proveedorValidator.validate(new ProveedorCreateRequest(
                "20123456789",
                "Prov",
                "correo@test.com",
                "999",
                "dir"
        ));
    }

    @Test
    void debeRechazarProveedorConRucDuplicado() {
        when(proveedorRepository.existsByRuc("20123456789")).thenReturn(true);
        ProveedorCreateRequest request = new ProveedorCreateRequest(
                "20123456789",
                "Prov",
                "correo@test.com",
                "999",
                "dir"
        );

        ValidationException exception = assertThrows(ValidationException.class, () -> proveedorValidator.validate(request));

        assertEquals(java.util.List.of("El ruc ya existe"), exception.getErrors());
    }
}
