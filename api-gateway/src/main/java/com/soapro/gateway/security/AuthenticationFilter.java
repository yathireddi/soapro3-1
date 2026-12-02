package com.soapro.gateway.security;

import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;

@Component
public class AuthenticationFilter extends AbstractGatewayFilterFactory<AuthenticationFilter.Config> {

    private final JwtUtil jwtUtil;

    @Autowired
    public AuthenticationFilter(JwtUtil jwtUtil) {
        super(Config.class);
        this.jwtUtil = jwtUtil;
    }

    public static class Config {
        // Configuration parameters if required
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();

            if (!request.getHeaders().containsKey(HttpHeaders.AUTHORIZATION)) {
                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                return exchange.getResponse().setComplete();
            }

            String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                return exchange.getResponse().setComplete();
            }

            String token = authHeader.substring(7);
            Claims claims;
            try {
                jwtUtil.validateToken(token);
                claims = jwtUtil.getClaims(token);
            } catch (Exception e) {
                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
                return exchange.getResponse().setComplete();
            }

            // Extract identity claims from validated JWT
            Object userIdObj = claims.get("userId");
            String userId = userIdObj != null ? String.valueOf(userIdObj) : "";
            String role = String.valueOf(claims.getOrDefault("role", "ROLE_STUDENT"));
            String username = claims.getSubject() != null ? claims.getSubject() : "";
            String email = String.valueOf(claims.getOrDefault("email", ""));

            String path = request.getURI().getPath();
            String method = request.getMethod() != null ? request.getMethod().name() : "";
            boolean userManagement = path.startsWith("/api/users/") || path.equals("/api/users");
            boolean courseAdminMutation = path.equals("/api/courses") && method.equals("POST")
                    || path.matches("/api/courses/\\d+") && (method.equals("PUT") || method.equals("DELETE"));
            if ((userManagement || courseAdminMutation) && !"ROLE_ADMIN".equals(role) && !"ADMIN".equals(role)) {
                exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN);
                return exchange.getResponse().setComplete();
            }

            // Secure identity propagation: Strip any client-forged headers and inject verified identity
            ServerHttpRequest mutatedRequest = request.mutate()
                    .headers(httpHeaders -> {
                        httpHeaders.remove("X-User-Id");
                        httpHeaders.remove("X-User-Role");
                        httpHeaders.remove("X-User-Name");
                        httpHeaders.remove("X-User-Email");
                        httpHeaders.remove("X-Gateway-Auth");
                        httpHeaders.remove("X-Internal-Call");
                    })
                    .header("X-User-Id", userId)
                    .header("X-User-Role", role)
                    .header("X-User-Name", username)
                    .header("X-User-Email", email)
                    .header("X-Gateway-Auth", "soapro-gateway-verified-token")
                    .build();

            return chain.filter(exchange.mutate().request(mutatedRequest).build());
        };
    }
}
