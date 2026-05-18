package com.demo.hexagonal.presentation.router;

import com.demo.hexagonal.presentation.handler.ProductoHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

@Configuration
public class ProductoRouter {

    @Bean("producto")
    public RouterFunction<ServerResponse> productoRoutes(ProductoHandler handler) {
        return RouterFunctions.route()
                .GET("/products",             handler::listar)
                .GET("/products/{id}",        handler::buscarPorId)
                .GET("/products/categoria",   handler::buscarPorCategoria)
                .POST("/products",            handler::crear)
                .PUT("/products/{id}",        handler::actualizar)
                .DELETE("/products/{id}",     handler::eliminar)
                .PATCH("/products/{id}/stock", handler::reducirStock)
                .build();
    }
}
