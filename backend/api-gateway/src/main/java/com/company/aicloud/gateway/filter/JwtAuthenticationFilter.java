package com.company.aicloud.gateway.filter;

import java.nio.charset.StandardCharsets;

import javax.crypto.SecretKey;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;

import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;

import org.springframework.core.Ordered;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;

import org.springframework.stereotype.Component;

import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

/**
 * JWT authentication filter.
 *
 * <p>
 * Validates JWT access tokens at the API Gateway.
 *
 * <p>
 * Expected header:
 *
 * <pre>
 * Authorization: Bearer eyJhbGciOi...
 * </pre>
 */
@Component
public class JwtAuthenticationFilter
        implements GlobalFilter, Ordered {

    private static final String BEARER_PREFIX =
            "Bearer ";

    private static final String USER_ID_HEADER =
            "X-User-ID";

    private static final String USERNAME_HEADER =
            "X-Username";

    private static final String ROLES_HEADER =
            "X-User-Roles";

    private final SecretKey secretKey;

    /**
     * Create JWT authentication filter.
     *
     * @param jwtSecret JWT signing secret
     */
    public JwtAuthenticationFilter(
            @Value("${jwt.secret}") String jwtSecret) {

        if (jwtSecret == null
                || jwtSecret.isBlank()) {

            throw new IllegalArgumentException(
                    "JWT secret must not be empty"
            );
        }

        if (jwtSecret.getBytes(
                StandardCharsets.UTF_8
        ).length < 32) {

            throw new IllegalArgumentException(
                    "JWT secret must contain at least 32 bytes"
            );
        }

        this.secretKey =
                Keys.hmacShaKeyFor(
                        jwtSecret.getBytes(
                                StandardCharsets.UTF_8
                        )
                );
    }

    @Override
    public Mono<Void> filter(
            ServerWebExchange exchange,
            GatewayFilterChain chain) {

        String path =
                exchange.getRequest()
                        .getURI()
                        .getPath();

        /*
         * Public endpoints do not require JWT.
         */
        if (isPublicPath(path)) {

            return chain.filter(exchange);
        }

        /*
         * CORS preflight.
         */
        if (exchange.getRequest()
                .getMethod()
                .name()
                .equalsIgnoreCase("OPTIONS")) {

            return chain.filter(exchange);
        }

        /*
         * Only API endpoints are protected.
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
         * Missing token.
         */
        if (authorization == null
                || !authorization.startsWith(
                        BEARER_PREFIX)) {

            return unauthorized(exchange);
        }

        String token =
                authorization.substring(
                        BEARER_PREFIX.length()
                ).trim();

        if (token.isBlank()) {

            return unauthorized(exchange);
        }

        try {

            Claims claims =
                    parseToken(token);

            String subject =
                    claims.getSubject();

            if (subject == null
                    || subject.isBlank()) {

                return unauthorized(exchange);
            }

            String username =
                    claims.get("username",
                            String.class);

            String roles =
                    claims.get("roles",
                            String.class);

            ServerWebExchange mutatedExchange =
                    exchange.mutate()
                            .request(
                                    exchange.getRequest()
                                            .mutate()
                                            .header(
                                                    USER_ID_HEADER,
                                                    subject
                                            )
                                            .header(
                                                    USERNAME_HEADER,
                                                    username != null
                                                            ? username
                                                            : subject
                                            )
                                            .header(
                                                    ROLES_HEADER,
                                                    roles != null
                                                            ? roles
                                                            : ""
                                            )
                                            .build()
                            )
                            .build();

            return chain.filter(
                    mutatedExchange
            );

        } catch (JwtException
                | IllegalArgumentException exception) {

            return unauthorized(exchange);
        }
    }

    /**
     * Parse and validate JWT.
     */
    private Claims parseToken(
            String token) {

        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Determine public endpoints.
     */
    private boolean isPublicPath(
            String path) {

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

        return Ordered.HIGHEST_PRECEDENCE + 30;
    }
}