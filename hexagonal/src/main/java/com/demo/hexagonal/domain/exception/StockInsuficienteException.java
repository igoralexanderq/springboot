package com.demo.hexagonal.domain.exception;

public class StockInsuficienteException extends RuntimeException {
    public StockInsuficienteException(String nombre, int stockActual, int cantidadSolicitada) {
        super("Stock insuficiente para '" + nombre + "'. Disponible: " + stockActual + ", Solicitado: " + cantidadSolicitada);
    }
}
