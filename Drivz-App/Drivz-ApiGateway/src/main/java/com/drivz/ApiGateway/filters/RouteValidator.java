package com.drivz.ApiGateway.filters;

import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Predicate;

@Component
public class RouteValidator {
    
    public static final List<String> openEndsPoints = List.of(
            "/api/v1/auth/signin",
            "/api/v1/auth/signup",
            "/api/v1/auth/validate",
//            "/api/gateway/test",
            "/eureka"
    );
    
    public Predicate<ServerHttpRequest> isSecured = 
            serverHttpRequest -> openEndsPoints.stream()
                    .noneMatch(uri -> serverHttpRequest.getURI().getPath().contains(uri));
}
