package com.demo.hexagonal.domain.adapter;

import com.demo.hexagonal.domain.model.entity.ProductoEntity;
import com.demo.hexagonal.domain.persistence.repository.ProductoRepository;
import com.demo.hexagonal.domain.service.IProductoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
@RequiredArgsConstructor
public class ProductoService implements IProductoService {
    private final ProductoRepository productoRepository;

    @Override
    public Flux<ProductoEntity> listar() {
        return productoRepository.listar();
    }
}
