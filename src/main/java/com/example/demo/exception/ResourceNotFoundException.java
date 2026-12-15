package com.example.demo.exception;

/**
 * Lançada quando um recurso solicitado não existe. Tratada em {@link GlobalExceptionHandler} (HTTP 404).
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
