package com.demo.hexagonal.infraestructure.persistence.mapper;

import com.demo.hexagonal.domain.model.entity.ProductoEntity;
import io.r2dbc.spi.Row;
import io.r2dbc.spi.RowMetadata;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.function.BiFunction;

@Component
public class ProductoRowMapper implements BiFunction<Row, RowMetadata, ProductoEntity> {

    @Override
    public ProductoEntity apply(Row row, RowMetadata metadata) {
        return mapRow(row, metadata);
    }

    public ProductoEntity mapRow(Row row, RowMetadata metadata) {
        ProductoEntity producto = new ProductoEntity();
        producto.setId(row.get("id_producto", Integer.class));
        producto.setCodigo(row.get("codigo", String.class));
        producto.setNombre(row.get("nombre", String.class));
        producto.setDescripcion(row.get("descripcion", String.class));
        producto.setPrecio(row.get("precio", BigDecimal.class));
        producto.setStock(row.get("stock", Integer.class));
        producto.setCategoria(row.get("categoria", String.class));
        producto.setActivo(row.get("activo", Boolean.class));
        producto.setFechaCreacion(row.get("fecha_creacion", LocalDateTime.class));
        producto.setFechaActualizacion(row.get("fecha_actualizacion", LocalDateTime.class));
        return producto;
    }
}
