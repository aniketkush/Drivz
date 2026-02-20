package com.drivz.ApiGateway.filters;

import com.drivz.ApiGateway.Util.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpCookie;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
public class AuthenticationFilter extends AbstractGatewayFilterFactory<AuthenticationFilter.Config> {

    @Autowired
    private RouteValidator routeValidator;
    @Autowired
    private JwtUtil jwtUtil;

    private static final Logger log = LoggerFactory.getLogger(AuthenticationFilter.class);

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            log.info("Gateway Filter called for path: {}", exchange.getRequest().getURI().getPath());

            if (!routeValidator.isSecured.test(exchange.getRequest())) {
                return chain.filter(exchange);
            }
            
            String token = extractToken(exchange);
            if(token == null){
                return unauthorized(exchange, "Missing token");
            }
            try{
                boolean isValid = validateToken(exchange,token);
                
                if(!isValid){
                    return unauthorized(exchange,"Invalid token");
                }
            }
            catch (Exception e){
                return unauthorized(exchange,"JWT validation failed");
            }

           return chain.filter(exchange);
        };
    }

    private String extractToken(ServerWebExchange exchange) {
        // header-based 
        String authHeader = exchange.getRequest()
                .getHeaders()
                .getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }

        // cookie-based
        HttpCookie cookie = exchange.getRequest()
                .getCookies()
                .getFirst("ACCESS_TOKEN");

        if (cookie != null) {
            return cookie.getValue();
        }

        // no token
        return "";
    }

    private boolean validateToken(ServerWebExchange exchange, String token) {
        try {
            log.info("Validating JWT");

            // Validate jwt locally for more secure
            boolean response = jwtUtil.validateToken(token, jwtUtil.extractEmail(token));
            log.info("Auth service response: {}", response);
            if (!response) {
                System.out.println("Invalid JWT Token");
                return false;
            }
        } catch (Exception e) {
            log.error("JWT validation failed", e);
            return false;
        }
        return true;
    }


    private Mono<Void> unauthorized(ServerWebExchange exchange, String message) {
        
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        exchange.getResponse().getHeaders().add(HttpHeaders.CONTENT_TYPE, "application/json");

        byte[] bytes = ("{\"error\": \"" + message + "\"}").getBytes();
        return exchange.getResponse()
                .writeWith(Mono.just(
                        exchange.getResponse()
                                .bufferFactory()
                                .wrap(bytes)));
    }


    public static class Config {

    }
}
