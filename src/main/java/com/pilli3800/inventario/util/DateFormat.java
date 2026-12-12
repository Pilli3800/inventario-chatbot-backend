package com.pilli3800.inventario.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class DateFormat {

    private static final DateTimeFormatter FORMATO_FECHA_HORA_PDF =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private DateFormat() {
    }

    public static String formatearFechaHora(LocalDateTime fechaHora) {
        return fechaHora != null ? fechaHora.format(FORMATO_FECHA_HORA_PDF) : "";
    }
}
