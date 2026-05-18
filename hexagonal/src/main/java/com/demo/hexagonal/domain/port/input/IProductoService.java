package com.demo.hexagonal.domain.port.input;

import com.demo.hexagonal.domain.model.entity.ProductoEntity;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface IProductoService {
    Flux<ProductoEntity> listar();
    Mono<ProductoEntity> buscarPorId(Integer id);
    Flux<ProductoEntity> buscarPorCategoria(String categoria);
    Mono<ProductoEntity> crear(ProductoEntity producto);
    Mono<ProductoEntity> actualizar(Integer id, ProductoEntity producto);
    Mono<Void> eliminar(Integer id);
    Mono<ProductoEntity> reducirStock(Integer id, int cantidad);
}
