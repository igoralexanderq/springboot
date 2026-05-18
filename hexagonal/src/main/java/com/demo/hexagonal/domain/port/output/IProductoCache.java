package com.demo.hexagonal.domain.port.output;

import com.demo.hexagonal.domain.model.entity.ProductoEntity;
import reactor.core.publisher.Mono;

public interface IProductoCache {
    Mono<ProductoEntity> obtenerDeCache(Integer id);
    Mono<Void> guardarEnCache(ProductoEntity producto);
    Mono<Void> invalidarCache(Integer id);
}
