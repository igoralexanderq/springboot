package com.demo.hexagonal.application.mapper;

import com.demo.hexagonal.domain.model.entity.ProductoEntity;
import com.demo.hexagonal.presentation.dto.request.ProductoRequestDTO;
import com.demo.hexagonal.presentation.dto.response.ProductoResponseDTO;
import org.springframework.stereotype.Component;

@Component
public class ProductoMapper {

    public ProductoEntity toEntity(ProductoRequestDTO dto) {
        ProductoEntity entity = new ProductoEntity();
        entity.setCodigo(dto.getCodigo());
        entity.setNombre(dto.getNombre());
        entity.setDescripcion(dto.getDescripcion());
        entity.setPrecio(dto.getPrecio());
        entity.setStock(dto.getStock());
        entity.setCategoria(dto.getCategoria());
        return entity;
    }

    public ProductoResponseDTO toResponse(ProductoEntity entity) {
        return ProductoResponseDTO.builder()
                .id(entity.getId())
                .codigo(entity.getCodigo())
                .nombre(entity.getNombre())
                .descripcion(entity.getDescripcion())
                .precio(entity.getPrecio())
                .stock(entity.getStock())
                .categoria(entity.getCategoria())
                .activo(entity.getActivo())
                .fechaCreacion(entity.getFechaCreacion())
                .fechaActualizacion(entity.getFechaActualizacion())
                .build();
    }
}
