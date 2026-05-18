package com.demo.hexagonal.infraestructure.cache;

import com.demo.hexagonal.domain.model.entity.ProductoEntity;
import com.demo.hexagonal.domain.port.output.IProductoCache;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProductoCacheAdapter implements IProductoCache {

    private static final String PREFIX = "producto:";
    private static final Duration TTL   = Duration.ofMinutes(10);

    private final ReactiveRedisTemplate<String, Object> redisTemplate;

    @Override
    public Mono<ProductoEntity> obtenerDeCache(Integer id) {
        String key = PREFIX + id;
        return redisTemplate.opsForValue()
                .get(key)
                .cast(ProductoEntity.class)
                .doOnNext(p -> log.info("[CACHE_HIT]  key={}", key))
                // doOnSuccess recibe null cuando el Mono termina vacío (cache miss)
                .doOnSuccess(p -> { if (p == null) log.info("[CACHE_MISS] key={}", key); });
    }

    @Override
    public Mono<Void> guardarEnCache(ProductoEntity producto) {
        String key = PREFIX + producto.getId();
        return redisTemplate.opsForValue()
                .set(key, producto, TTL)
                .doOnSuccess(r -> log.info("[CACHE_SET] key={}", key))
                .then();
    }

    @Override
    public Mono<Void> invalidarCache(Integer id) {
        String key = PREFIX + id;
        return redisTemplate.delete(key)
                .doOnSuccess(r -> log.info("[CACHE_DEL] key={}", key))
                .then();
    }
}
