package com.demo.hexagonal.domain.exception;

public class CodigoDuplicadoException extends RuntimeException {
    public CodigoDuplicadoException(String codigo) {
        super("El código '" + codigo + "' ya está en uso");
    }
}
