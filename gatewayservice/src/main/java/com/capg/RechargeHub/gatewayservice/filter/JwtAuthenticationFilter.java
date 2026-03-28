package com.capg.RechargeHub.gatewayservice.filter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import org.springframework.http.server.reactive.ServerHttpRequest;

import com.capg.RechargeHub.gatewayservice.util.JwtUtil;

import reactor.core.publisher.Mono;
import reactor.core.publisher.Flux;

@Component
public class JwtAuthenticationFilter extends AbstractGatewayFilterFactory<JwtAuthenticationFilter.Config> {

    @Autowired
    private JwtUtil jwtUtil;

    public JwtAuthenticationFilter() {
        super(Config.class);   // ✅ removed setName()
    }

    public static class Config {
        // Configuration class if needed in future
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {

            // ✅ Public endpoints bypass
            if (isPublicPath(exchange.getRequest().getURI().getPath())) {
                return chain.filter(exchange);
            }

            String authHeader = exchange.getRequest().getHeaders().getFirst("Authorization");

            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return onError(exchange, "Missing or invalid Authorization header", 401);
            }

            String token = authHeader.substring(7);

            try {
                // ✅ Validate token
                if (!jwtUtil.validateToken(token)) {
                    return onError(exchange, "Invalid or expired token", 401);
                }

                // ✅ Extract data
                Long userId = jwtUtil.extractUserId(token);
                String email = jwtUtil.extractUsername(token);
                String role = jwtUtil.extractRole(token);

                // ✅ Add headers for downstream services
                ServerHttpRequest mutatedRequest = exchange.getRequest().mutate()
                        .header("X-User-Id", String.valueOf(userId))
                        .header("X-User-Email", email)
                        .header("X-User-Role", role)
                        .build();

                ServerWebExchange modifiedExchange = exchange.mutate()
                        .request(mutatedRequest)
                        .build();

                return chain.filter(modifiedExchange);

            } catch (Exception e) {
                return onError(exchange, "Token validation failed: " + e.getMessage(), 401);
            }
        };
    }

    /**
     * Public endpoints (no auth required)
     */
    private boolean isPublicPath(String path) {
        return path.startsWith("/users/login") ||
               path.startsWith("/users/register") ||
               path.startsWith("/swagger-ui") ||
               path.startsWith("/v3/api-docs") ||
               path.startsWith("/swagger-ui.html") ||
               path.startsWith("/actuator/health");
    }

    /**
     * Error handler (FIXED)
     */
    private Mono<Void> onError(ServerWebExchange exchange, String message, int status) {
        exchange.getResponse().setStatusCode(org.springframework.http.HttpStatus.valueOf(status));
        exchange.getResponse().getHeaders().setContentType(org.springframework.http.MediaType.APPLICATION_JSON);

        String body = String.format("{\"error\": \"%s\", \"status\": %d}", message, status);

        return exchange.getResponse().writeWith(
                Flux.just(
                        exchange.getResponse().bufferFactory().wrap(body.getBytes())
                )
        );
    }
}