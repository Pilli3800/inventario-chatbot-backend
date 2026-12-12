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

    public static String limit(String response, int maxChars) {
        return limit(response, maxChars,
                "[Resultado limitado para reducir el contexto enviado al modelo.]");
    }

    public static String limit(String response, int maxChars, String mensajeLimite) {
        if (response == null || response.length() <= maxChars) {
            return response;
        }

        int corte = response.lastIndexOf(System.lineSeparator(), maxChars);
        if (corte <= 0) {
            corte = maxChars;
        }

        return response.substring(0, corte)
                + System.lineSeparator()
                + mensajeLimite;
    }
}
