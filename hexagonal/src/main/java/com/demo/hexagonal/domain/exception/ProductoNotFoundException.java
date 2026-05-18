package com.demo.hexagonal.domain.exception;

public class ProductoNotFoundException extends RuntimeException {
    public ProductoNotFoundException(Integer id) {
        super("El producto con id " + id + " no existe");
    }
}
