package com.demo.hexagonal.application.command;

import com.demo.hexagonal.domain.model.entity.ProductoEntity;
import com.demo.hexagonal.domain.service.IProductoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

@Component
@RequiredArgsConstructor
public class ProductoCommand {
    private final IProductoService productoService;

    public Flux<ProductoEntity> listar() {
        return productoService.listar();
    }
}
