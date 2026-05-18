package com.demo.hexagonal.infraestructure.persistence.repository;

import com.demo.hexagonal.domain.model.entity.ProductoEntity;
import com.demo.hexagonal.domain.port.output.IProductoRepository;
import com.demo.hexagonal.infraestructure.persistence.mapper.ProductoRowMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Log4j2
@Repository
@RequiredArgsConstructor
public class ProductoRepositoryAdapter implements IProductoRepository {

    private final DatabaseClient databaseClient;
    private final ProductoRowMapper rowMapper;

    @Override
    public Flux<ProductoEntity> listar() {
        String sql = """
                SELECT id_producto, codigo, nombre, descripcion,
                       precio, stock, categoria, activo,
                       fecha_creacion, fecha_actualizacion
                FROM inventario.producto
                """;
        log.info("[PRODUCTO_LIST]");
        return databaseClient.sql(sql)
                .map(rowMapper::mapRow)
                .all();
    }

    @Override
    public Mono<ProductoEntity> buscarPorId(Integer id) {
        String sql = """
                SELECT id_producto, codigo, nombre, descripcion,
                       precio, stock, categoria, activo,
                       fecha_creacion, fecha_actualizacion
                FROM inventario.producto
                WHERE id_producto = :id
                """;
        log.info("[PRODUCTO_FIND_BY_ID] id={}", id);
        return databaseClient.sql(sql)
                .bind("id", id)
                .map(rowMapper::mapRow)
                .one();
    }

    @Override
    public Mono<ProductoEntity> buscarPorCodigo(String codigo) {
        String sql = """
                SELECT id_producto, codigo, nombre, descripcion,
                       precio, stock, categoria, activo,
                       fecha_creacion, fecha_actualizacion
                FROM inventario.producto
                WHERE codigo = :codigo
                """;
        return databaseClient.sql(sql)
                .bind("codigo", codigo)
                .map(rowMapper::mapRow)
                .one();
    }

    @Override
    public Flux<ProductoEntity> buscarPorCategoria(String categoria) {
        String sql = """
                SELECT id_producto, codigo, nombre, descripcion,
                       precio, stock, categoria, activo,
                       fecha_creacion, fecha_actualizacion
                FROM inventario.producto
                WHERE categoria = :categoria
                """;
        return databaseClient.sql(sql)
                .bind("categoria", categoria)
                .map(rowMapper::mapRow)
                .all();
    }

    @Override
    public Mono<ProductoEntity> guardar(ProductoEntity producto) {
        String sql = """
                INSERT INTO inventario.producto
                    (codigo, nombre, descripcion, precio, stock, categoria, activo, fecha_creacion, fecha_actualizacion)
                VALUES
                    (:codigo, :nombre, :descripcion, :precio, :stock, :categoria, :activo, :fechaCreacion, :fechaActualizacion)
                RETURNING id_producto, codigo, nombre, descripcion, precio, stock,
                          categoria, activo, fecha_creacion, fecha_actualizacion
                """;
        log.info("[PRODUCTO_INSERT] codigo={}", producto.getCodigo());
        return databaseClient.sql(sql)
                .bind("codigo",            producto.getCodigo())
                .bind("nombre",            producto.getNombre())
                .bind("descripcion",       producto.getDescripcion())
                .bind("precio",            producto.getPrecio())
                .bind("stock",             producto.getStock())
                .bind("categoria",         producto.getCategoria())
                .bind("activo",            producto.getActivo())
                .bind("fechaCreacion",     producto.getFechaCreacion())
                .bind("fechaActualizacion", producto.getFechaActualizacion())
                .map(rowMapper::mapRow)
                .one();
    }

    @Override
    public Mono<ProductoEntity> actualizar(ProductoEntity producto) {
        String sql = """
                UPDATE inventario.producto
                SET nombre              = :nombre,
                    descripcion         = :descripcion,
                    precio              = :precio,
                    stock               = :stock,
                    categoria           = :categoria,
                    activo              = :activo,
                    fecha_actualizacion = :fechaActualizacion
                WHERE id_producto = :id
                RETURNING id_producto, codigo, nombre, descripcion, precio, stock,
                          categoria, activo, fecha_creacion, fecha_actualizacion
                """;
        log.info("[PRODUCTO_UPDATE] id={}", producto.getId());
        return databaseClient.sql(sql)
                .bind("nombre",            producto.getNombre())
                .bind("descripcion",       producto.getDescripcion())
                .bind("precio",            producto.getPrecio())
                .bind("stock",             producto.getStock())
                .bind("categoria",         producto.getCategoria())
                .bind("activo",            producto.getActivo())
                .bind("fechaActualizacion", producto.getFechaActualizacion())
                .bind("id",               producto.getId())
                .map(rowMapper::mapRow)
                .one();
    }

    @Override
    public Mono<Void> eliminar(Integer id) {
        String sql = "DELETE FROM inventario.producto WHERE id_producto = :id";
        log.info("[PRODUCTO_DELETE] id={}", id);
        return databaseClient.sql(sql)
                .bind("id", id)
                .then();
    }
}
