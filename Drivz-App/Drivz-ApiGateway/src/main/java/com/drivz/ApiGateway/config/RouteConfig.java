package com.drivz.ApiGateway.config;

import com.drivz.ApiGateway.filters.AuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RouteConfig {
    @Autowired
    private AuthenticationFilter authenticationFilter;


    @Bean
    public RouteLocator routeLocator(RouteLocatorBuilder builder) {
        return
                builder.routes()
                        .route(r -> r.path("/api/socket/**")
                                .filters(f -> f.filter(authenticationFilter.apply(new AuthenticationFilter.Config())))
                                .uri("lb://drivz-socketServer"))

                        .route(r -> r.path("/api/location/**")
                                .filters(f -> f.filter(authenticationFilter.apply(new AuthenticationFilter.Config())))
                                .uri("lb://drivz-locationService"))

                        .route(r -> r.path("/api/booking/**")
                                .filters(f -> f.filter(authenticationFilter.apply(new AuthenticationFilter.Config())))
                                .uri("lb://drivz-bookingService"))

                        .route(r -> r.path("/api/review/**")
                                .filters(f -> f.filter(authenticationFilter.apply(new AuthenticationFilter.Config())))
                                .uri("lb://drivz-reviewService"))

                        .route(r -> r.path("/api/**")
                                .filters(f -> f.filter(authenticationFilter.apply(new AuthenticationFilter.Config())))
                                .uri("lb://drivz-authService"))
                        
                        .build();
    }

}
