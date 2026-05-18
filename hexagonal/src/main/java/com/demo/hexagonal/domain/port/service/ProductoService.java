package com.demo.hexagonal.domain.port.service;

import com.demo.hexagonal.domain.exception.CodigoDuplicadoException;
import com.demo.hexagonal.domain.exception.ProductoNotFoundException;
import com.demo.hexagonal.domain.model.entity.ProductoEntity;
import com.demo.hexagonal.domain.port.input.IProductoService;
import com.demo.hexagonal.domain.port.output.IProductoCache;
import com.demo.hexagonal.domain.port.output.IProductoMailService;
import com.demo.hexagonal.domain.port.output.IProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ProductoService implements IProductoService {

    // Puertos de salida — el dominio solo conoce las interfaces, no las implementaciones
    private final IProductoRepository productoRepository;
    private final IProductoCache productoCache;
    private final IProductoMailService productoMailService;

    @Override
    public Flux<ProductoEntity> listar() {
        return productoRepository.listar();
    }

    @Override
    public Mono<ProductoEntity> buscarPorId(Integer id) {
        // 1. Busca en caché; si no está, consulta la BD y lo guarda en caché
        return productoCache.obtenerDeCache(id)
                .switchIfEmpty(
                        productoRepository.buscarPorId(id)
                                .switchIfEmpty(Mono.error(new ProductoNotFoundException(id)))
                                .flatMap(p -> productoCache.guardarEnCache(p).thenReturn(p))
                );
    }

    @Override
    public Flux<ProductoEntity> buscarPorCategoria(String categoria) {
        return productoRepository.buscarPorCategoria(categoria);
    }

    @Override
    public Mono<ProductoEntity> crear(ProductoEntity producto) {
        // Regla de negocio: no se permiten códigos duplicados
        return productoRepository.buscarPorCodigo(producto.getCodigo())
                .flatMap(existing -> Mono.<ProductoEntity>error(new CodigoDuplicadoException(producto.getCodigo())))
                .switchIfEmpty(Mono.defer(() -> {
                    producto.setActivo(true);
                    producto.setFechaCreacion(LocalDateTime.now());
                    producto.setFechaActualizacion(LocalDateTime.now());
                    return productoRepository.guardar(producto);
                }));
    }

    @Override
    public Mono<ProductoEntity> actualizar(Integer id, ProductoEntity producto) {
        return productoRepository.buscarPorId(id)
                .switchIfEmpty(Mono.error(new ProductoNotFoundException(id)))
                .flatMap(existente -> {
                    existente.setNombre(producto.getNombre());
                    existente.setDescripcion(producto.getDescripcion());
                    existente.actualizarPrecio(producto.getPrecio()); // regla: precio > 0
                    existente.setCategoria(producto.getCategoria());
                    existente.setFechaActualizacion(LocalDateTime.now());
                    return productoRepository.actualizar(existente);
                })
                .flatMap(actualizado -> productoCache.invalidarCache(id).thenReturn(actualizado));
    }

    @Override
    public Mono<Void> eliminar(Integer id) {
        return productoRepository.buscarPorId(id)
                .switchIfEmpty(Mono.error(new ProductoNotFoundException(id)))
                .flatMap(p -> productoRepository.eliminar(id))
                .then(productoCache.invalidarCache(id));
    }

    @Override
    public Mono<ProductoEntity> reducirStock(Integer id, int cantidad) {
        return productoRepository.buscarPorId(id)
                .switchIfEmpty(Mono.error(new ProductoNotFoundException(id)))
                .flatMap(producto -> {
                    producto.reducirStock(cantidad); // regla: lanza excepción si no hay stock
                    producto.setFechaActualizacion(LocalDateTime.now());
                    return productoRepository.actualizar(producto);
                })
                .flatMap(producto -> {
                    // Regla: notificar si el stock queda por debajo de 5 unidades
                    if (producto.getStock() < 5) {
                        return productoMailService
                                .notificarStockBajo(producto.getNombre(), producto.getStock())
                                .thenReturn(producto);
                    }
                    return Mono.just(producto);
                })
                .flatMap(producto -> productoCache.invalidarCache(id).thenReturn(producto));
    }
}
