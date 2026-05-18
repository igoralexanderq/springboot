package com.demo.hexagonal.presentation.exception;

import com.demo.hexagonal.domain.exception.CodigoDuplicadoException;
import com.demo.hexagonal.domain.exception.ProductoNotFoundException;
import com.demo.hexagonal.domain.exception.StockInsuficienteException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebExceptionHandler;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Slf4j
@Component
@Order(-2)
@RequiredArgsConstructor
public class GlobalExceptionHandler implements WebExceptionHandler {

    // ObjectMapper auto-configurado por Spring Boot (incluye JavaTimeModule para LocalDateTime)
    private final ObjectMapper objectMapper;

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        HttpStatusCode status;
        String mensaje;

        if (ex instanceof ProductoNotFoundException) {
            status = HttpStatusCode.valueOf(404);
            mensaje = ex.getMessage();
        } else if (ex instanceof CodigoDuplicadoException) {
            status = HttpStatusCode.valueOf(409);
            mensaje = ex.getMessage();
        } else if (ex instanceof StockInsuficienteException) {
            status = HttpStatusCode.valueOf(422);
            mensaje = ex.getMessage();
        } else if (ex instanceof IllegalArgumentException) {
            status = HttpStatusCode.valueOf(400);
            mensaje = ex.getMessage();
        } else {
            status = HttpStatusCode.valueOf(500);
            mensaje = "Error interno del servidor";
            log.error("[ERROR_NO_CONTROLADO] {}", ex.getMessage(), ex);
        }

        ErrorResponse errorResponse = ErrorResponse.builder()
                .status(status.value())
                .error(resolverDescripcion(status.value()))
                .mensaje(mensaje)
                .timestamp(LocalDateTime.now())
                .path(exchange.getRequest().getPath().value())
                .build();

        exchange.getResponse().setStatusCode(status);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);

        try {
            byte[] bytes = objectMapper.writeValueAsBytes(errorResponse);
            DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(bytes);
            return exchange.getResponse().writeWith(Mono.just(buffer));
        } catch (Exception e) {
            log.error("[ERROR_SERIALIZACION]", e);
            return exchange.getResponse().setComplete();
        }
    }

    private String resolverDescripcion(int status) {
        return switch (status) {
            case 400 -> "Bad Request";
            case 404 -> "Not Found";
            case 409 -> "Conflict";
            case 422 -> "Unprocessable Entity";
            default  -> "Internal Server Error";
        };
    }
}
