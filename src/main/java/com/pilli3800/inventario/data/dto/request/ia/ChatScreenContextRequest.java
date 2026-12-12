package com.pilli3800.inventario.data.dto.request.ia;

import java.util.List;
import jakarta.validation.constraints.Size;

public record ChatScreenContextRequest(
        @Size(max = 500) String ruta,
        @Size(max = 500) String titulo,
        @Size(max = 500) String modulo,
        @Size(max = 20) List<@Size(max = 500) String> elementosVisibles,
        @Size(max = 20) List<@Size(max = 500) String> accionesDisponibles
) {
}
