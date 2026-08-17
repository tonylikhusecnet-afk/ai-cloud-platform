package com.company.aicloud.gateway.filter;

import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;

import org.springframework.core.Ordered;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;

import org.springframework.stereotype.Component;

import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

/**
 * Authentication filter.
 *
 * <p>
 * Determines whether a request is public or protected.
 *
 * <p>
 * Public endpoints do not require authentication.
 * Protected endpoints require an Authorization header.
 */
@Component
public class AuthenticationFilter
        implements GlobalFilter, Ordered {

    private static final String BEARER_PREFIX =
            "Bearer ";

    @Override
    public Mono<Void> filter(
            ServerWebExchange exchange,
            GatewayFilterChain chain) {

        String path =
                exchange.getRequest()
                        .getURI()
                        .getPath();

        /*
         * Public endpoints.
         */
        if (isPublicPath(path)) {

            return chain.filter(exchange);
        }

        /*
         * CORS preflight request.
         */
        if ("OPTIONS".equalsIgnoreCase(
                exchange.getRequest()
                        .getMethod()
                        .name())) {

            return chain.filter(exchange);
        }

        /*
         * Only /api/** requires authentication.
         */
        if (!path.startsWith("/api/")) {

            return chain.filter(exchange);
        }

        String authorization =
                exchange.getRequest()
                        .getHeaders()
                        .getFirst(
                                HttpHeaders.AUTHORIZATION
                        );

        /*
         * Missing Authorization header.
         */
        if (authorization == null
                || authorization.isBlank()) {

            return unauthorized(exchange);
        }

        /*
         * Require Bearer authentication.
         */
        if (!authorization.startsWith(
                BEARER_PREFIX)) {

            return unauthorized(exchange);
        }

        /*
         * JWT validation is performed by
         * JwtAuthenticationFilter.
         */
        return chain.filter(exchange);
    }

    /**
     * Determine whether the request is public.
     */
    private boolean isPublicPath(String path) {

        return path.equals("/")
                || path.equals("/favicon.ico")
                || path.equals("/actuator")
                || path.startsWith("/actuator/health")
                || path.equals("/actuator/info")
                || path.equals("/swagger-ui.html")
                || path.startsWith("/swagger-ui/")
                || path.startsWith("/v3/api-docs/")
                || path.startsWith("/webjars/");
    }

    /**
     * Return HTTP 401.
     */
    private Mono<Void> unauthorized(
            ServerWebExchange exchange) {

        exchange.getResponse()
                .setStatusCode(
                        HttpStatus.UNAUTHORIZED
                );

        return exchange.getResponse()
                .setComplete();
    }

    @Override
    public int getOrder() {

        return Ordered.HIGHEST_PRECEDENCE + 20;
    }
}