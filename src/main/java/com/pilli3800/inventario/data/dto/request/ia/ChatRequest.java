package com.pilli3800.inventario.data.dto.request.ia;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.Valid;

public record ChatRequest(
        @NotBlank(message = "El mensaje es obligatorio")
        @Size(max = 4000, message = "El mensaje no puede superar 4000 caracteres")
        String message,
        @Size(max = 36, message = "El identificador de sesion no es valido")
        String sessionId,
        @Valid ChatScreenContextRequest contextoPantalla
) {
}
