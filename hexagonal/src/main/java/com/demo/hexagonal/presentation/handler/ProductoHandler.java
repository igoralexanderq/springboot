package com.demo.hexagonal.presentation.handler;

import com.demo.hexagonal.application.command.ProductoCommand;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Component
@Slf4j
@RequiredArgsConstructor
public class ProductoHandler {
    private final ProductoCommand productoCommand;

    public Mono<ServerResponse> listar(ServerRequest request) {
        return ServerResponse.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(
                        productoCommand.listar(),
                        com.demo.hexagonal.domain.model.entity.ProductoEntity.class
                );
    }
}
