package com.example.apigw;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayRoutesConfig {

    @Bean
    public RouteLocator routeLocator(
            RouteLocatorBuilder builder,
            @Value("${services.order.base-url:http://localhost:8081}") String orderServiceBaseUrl
    ) {
        return builder.routes()
                .route("orders-service-route", route -> route
                        .path("/api/v1/orders/**")
                        .uri(orderServiceBaseUrl))
                .build();
    }
}
