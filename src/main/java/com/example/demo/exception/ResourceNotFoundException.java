package com.example.demo.exception;

/**
 * Lançada quando um recurso pedido não existe.
 * O {@link GlobalExceptionHandler} converte esta exceção em uma resposta 404.
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
