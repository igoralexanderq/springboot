package com.demo.hexagonal.domain.persistence.repository;

import com.demo.hexagonal.domain.model.entity.ProductoEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Log4j2
@Repository
@RequiredArgsConstructor
public class ProductoRepository {

    private final DatabaseClient databaseClient;

    public Flux<ProductoEntity> listar() {
        return executeListarQuery();
    }

    private Flux<ProductoEntity> executeListarQuery() {
        String sql = """
                SELECT 
                    id_producto,
                    codigo,
                    nombre,
                    descripcion,
                    precio,
                    stock,
                    categoria,
                    activo,
                    fecha_creacion,
                    fecha_actualizacion
                FROM inventario.producto
                """;

        log.info("[PRODUCTO_LIST]");

        return databaseClient.sql(sql)
                .map((row, metadata) -> {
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
                })
                .all();
    }
}