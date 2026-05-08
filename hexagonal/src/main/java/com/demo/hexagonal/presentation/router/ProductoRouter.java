package com.demo.hexagonal.presentation.router;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;
import com.demo.hexagonal.presentation.handler.ProductoHandler;


@Configuration
public class ProductoRouter {
    @Bean("producto")
    public RouterFunction<ServerResponse> productoRoutes(ProductoHandler handler) {
        return RouterFunctions.route()
                .GET("/products", handler::listar)
                .build();
    }


}
