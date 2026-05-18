package com.demo.hexagonal.domain.port.output;

import reactor.core.publisher.Mono;

public interface IProductoMailService {
    Mono<Void> enviarNotificacion(String destinatario, String asunto, String mensaje);
    Mono<Void> notificarStockBajo(String nombreProducto, int stockActual);
}
