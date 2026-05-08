package com.demo.hexagonal.domain.service;

import com.demo.hexagonal.domain.model.entity.ProductoEntity;
import reactor.core.publisher.Flux;

public interface IProductoService {
    Flux<ProductoEntity> listar();
}
