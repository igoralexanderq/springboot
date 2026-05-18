package com.demo.hexagonal.application.query;

import com.demo.hexagonal.application.mapper.ProductoMapper;
import com.demo.hexagonal.domain.port.input.IProductoService;
import com.demo.hexagonal.presentation.dto.response.ProductoResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class ProductoQuery {

    private final IProductoService productoService;
    private final ProductoMapper productoMapper;

    public Flux<ProductoResponseDTO> listar() {
        return productoService.listar()
                .map(productoMapper::toResponse);
    }

    public Mono<ProductoResponseDTO> buscarPorId(Integer id) {
        return productoService.buscarPorId(id)
                .map(productoMapper::toResponse);
    }

    public Flux<ProductoResponseDTO> buscarPorCategoria(String categoria) {
        return productoService.buscarPorCategoria(categoria)
                .map(productoMapper::toResponse);
    }
}
