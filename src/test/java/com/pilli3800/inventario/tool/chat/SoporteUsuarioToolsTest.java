package com.pilli3800.inventario.tool.chat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class SoporteUsuarioToolsTest {

    private final SoporteUsuarioTools tools = new SoporteUsuarioTools();

    @Test
    void orientaPantallaActual() {
        String texto = tools.obtenerAyudaPantallaActual(
                "/inventario",
                "Inventario",
                "stock",
                "tabla",
                "ver"
        );

        assertTrue(texto.contains("Estas orientando"));
        assertTrue(texto.contains("Pantalla: Inventario"));
    }

    @Test
    void describePantallasSegunContexto() {
        String solicitud = tools.obtenerAyudaPantallaActual("/solicitudes", "Solicitudes", "gestion", null, null);
        String movimiento = tools.obtenerAyudaPantallaActual("/movimientos", "Movimientos", "inventario", null, null);
        String usuario = tools.obtenerAyudaPantallaActual("/usuarios", "Usuarios", "admin", null, null);
        String general = tools.obtenerAyudaPantallaActual(null, null, null, " ", " ");

        assertTrue(solicitud.contains("solicitudes del sistema"));
        assertTrue(movimiento.contains("movimientos de inventario"));
        assertTrue(usuario.contains("informacion de usuarios"));
        assertTrue(general.contains("Explica de forma general"));
    }
}
