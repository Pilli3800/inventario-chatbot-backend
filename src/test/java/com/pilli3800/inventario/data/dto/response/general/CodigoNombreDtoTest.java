package com.pilli3800.inventario.data.dto.response.general;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CodigoNombreDtoTest {

    @Test
    void debeGuardarCodigoYNombre() {
        CodigoNombreDto dto = new CodigoNombreDto("C1", "Nombre");

        assertEquals("C1", dto.codigo());
        assertEquals("Nombre", dto.nombre());
    }
}
