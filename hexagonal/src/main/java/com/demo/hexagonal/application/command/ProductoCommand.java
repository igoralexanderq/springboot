package com.demo.hexagonal.application.command;

import com.demo.hexagonal.application.mapper.ProductoMapper;
import com.demo.hexagonal.domain.port.input.IProductoService;
import com.demo.hexagonal.presentation.dto.request.ProductoRequestDTO;
import com.demo.hexagonal.presentation.dto.response.ProductoResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class ProductoCommand {

    private final IProductoService productoService;
    private final ProductoMapper productoMapper;

    public Mono<ProductoResponseDTO> crear(ProductoRequestDTO dto) {
        return productoService.crear(productoMapper.toEntity(dto))
                .map(productoMapper::toResponse);
    }

    public Mono<ProductoResponseDTO> actualizar(Integer id, ProductoRequestDTO dto) {
        return productoService.actualizar(id, productoMapper.toEntity(dto))
                .map(productoMapper::toResponse);
    }

    public Mono<Void> eliminar(Integer id) {
        return productoService.eliminar(id);
    }

    public Mono<ProductoResponseDTO> reducirStock(Integer id, int cantidad) {
        return productoService.reducirStock(id, cantidad)
                .map(productoMapper::toResponse);
    }
}
