package com.pilli3800.inventario.exception;

public class ChatProcessingException extends RuntimeException {

    public ChatProcessingException(Throwable cause) {
        super("No fue posible procesar la solicitud.", cause);
    }
}
