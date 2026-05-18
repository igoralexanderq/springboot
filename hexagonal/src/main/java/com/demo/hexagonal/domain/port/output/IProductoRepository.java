package com.demo.hexagonal.domain.port.output;

import com.demo.hexagonal.domain.model.entity.ProductoEntity;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface IProductoRepository {
    Flux<ProductoEntity> listar();
    Mono<ProductoEntity> buscarPorId(Integer id);
    Mono<ProductoEntity> buscarPorCodigo(String codigo);
    Flux<ProductoEntity> buscarPorCategoria(String categoria);
    Mono<ProductoEntity> guardar(ProductoEntity producto);
    Mono<ProductoEntity> actualizar(ProductoEntity producto);
    Mono<Void> eliminar(Integer id);
}
