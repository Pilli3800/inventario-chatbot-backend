package com.pilli3800.inventario.util;

public final class ToolResponseLimiter {

    private static final int MAX_CHARS = 3000;

    private ToolResponseLimiter() {
    }

    public static String limit(String response) {
        if (response == null || response.length() <= MAX_CHARS) {
            return response;
        }

        return response.substring(0, MAX_CHARS)
                + System.lineSeparator()
                + "[Resultado limitado para reducir el contexto enviado al modelo.]";
    }
}
