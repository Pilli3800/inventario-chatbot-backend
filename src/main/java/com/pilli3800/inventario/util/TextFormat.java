package com.pilli3800.inventario.util;

public final class TextFormat {

    private TextFormat() {
    }

    public static String reemplazarNuloPorVacio(String valor) {
        return valor != null ? valor : "";
    }
}
