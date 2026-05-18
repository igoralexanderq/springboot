package com.demo.hexagonal.infraestructure.external;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

@Slf4j
@Component
public class PrecioProveedorAdapter {

    private final WebClient webClient;

    public PrecioProveedorAdapter(
            @Value("${proveedor.precio.url:http://localhost:9090}") String baseUrl) {
        this.webClient = WebClient.builder().baseUrl(baseUrl).build();
    }

    public Mono<BigDecimal> consultarPrecio(String codigoProducto) {
        log.info("[PROVEEDOR_PRECIO] consultando precio para codigo={}", codigoProducto);
        return webClient.get()
                .uri("/precios/{codigo}", codigoProducto)
                .retrieve()
                .bodyToMono(BigDecimal.class)
                .doOnNext(precio -> log.info("[PROVEEDOR_PRECIO] codigo={} precio={}", codigoProducto, precio))
                .onErrorResume(e -> {
                    log.error("[PROVEEDOR_PRECIO] Error para codigo={}: {}", codigoProducto, e.getMessage());
                    return Mono.empty();
                });
    }
}
