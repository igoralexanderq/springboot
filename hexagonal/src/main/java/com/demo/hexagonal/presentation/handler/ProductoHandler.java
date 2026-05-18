package com.demo.hexagonal.presentation.handler;

import com.demo.hexagonal.application.command.ProductoCommand;
import com.demo.hexagonal.application.query.ProductoQuery;
import com.demo.hexagonal.presentation.dto.request.ProductoRequestDTO;
import com.demo.hexagonal.presentation.dto.response.ProductoResponseDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Slf4j
@Component
@RequiredArgsConstructor
public class ProductoHandler {

    private final ProductoCommand productoCommand;
    private final ProductoQuery productoQuery;

    // GET /products
    public Mono<ServerResponse> listar(ServerRequest request) {
        return ServerResponse.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(productoQuery.listar(), ProductoResponseDTO.class);
    }

    // GET /products/{id}
    public Mono<ServerResponse> buscarPorId(ServerRequest request) {
        Integer id = Integer.valueOf(request.pathVariable("id"));
        return productoQuery.buscarPorId(id)
                .flatMap(dto -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(dto));
    }

    // GET /products/categoria?nombre=ELECTRONICA
    public Mono<ServerResponse> buscarPorCategoria(ServerRequest request) {
        String categoria = request.queryParam("nombre").orElse("");
        return ServerResponse.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(productoQuery.buscarPorCategoria(categoria), ProductoResponseDTO.class);
    }

    // POST /products
    public Mono<ServerResponse> crear(ServerRequest request) {
        return request.bodyToMono(ProductoRequestDTO.class)
                .flatMap(productoCommand::crear)
                .flatMap(dto -> ServerResponse.status(HttpStatus.CREATED)
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(dto));
    }

    // PUT /products/{id}
    public Mono<ServerResponse> actualizar(ServerRequest request) {
        Integer id = Integer.valueOf(request.pathVariable("id"));
        return request.bodyToMono(ProductoRequestDTO.class)
                .flatMap(dto -> productoCommand.actualizar(id, dto))
                .flatMap(dto -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(dto));
    }

    // DELETE /products/{id}
    public Mono<ServerResponse> eliminar(ServerRequest request) {
        Integer id = Integer.valueOf(request.pathVariable("id"));
        return productoCommand.eliminar(id)
                .then(ServerResponse.noContent().build());
    }

    // PATCH /products/{id}/stock?cantidad=3
    public Mono<ServerResponse> reducirStock(ServerRequest request) {
        Integer id = Integer.valueOf(request.pathVariable("id"));
        int cantidad = Integer.parseInt(request.queryParam("cantidad").orElse("1"));
        return productoCommand.reducirStock(id, cantidad)
                .flatMap(dto -> ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(dto));
    }
}
