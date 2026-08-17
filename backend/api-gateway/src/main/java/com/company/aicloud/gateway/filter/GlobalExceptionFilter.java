package com.company.aicloud.gateway.filter;

import java.nio.charset.StandardCharsets;
import java.time.Instant;

import com.fasterxml.jackson.databind.ObjectMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;

import org.springframework.core.Ordered;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import org.springframework.stereotype.Component;

import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

/**
 * Global gateway exception filter.
 *
 * <p>
 * Converts unexpected exceptions into a
 * consistent JSON error response.
 */
@Component
public class GlobalExceptionFilter
        implements GlobalFilter, Ordered {

    private static final Logger log =
            LoggerFactory.getLogger(
                    GlobalExceptionFilter.class
            );

    private final ObjectMapper objectMapper;

    public GlobalExceptionFilter(
            ObjectMapper objectMapper) {

        this.objectMapper = objectMapper;
    }

    @Override
    public Mono<Void> filter(
            ServerWebExchange exchange,
            GatewayFilterChain chain) {

        return chain
                .filter(exchange)
                .onErrorResume(
                        Throwable.class,
                        error ->
                                handleException(
                                        exchange,
                                        error
                                )
                );
    }

    /**
     * Convert exception to JSON response.
     */
    private Mono<Void> handleException(
            ServerWebExchange exchange,
            Throwable error) {

        log.error(
                "Unhandled gateway exception",
                error
        );

        if (exchange.getResponse()
                .isCommitted()) {

            return Mono.error(error);
        }

        String requestId =
                exchange.getRequest()
                        .getHeaders()
                        .getFirst(
                                "X-Request-ID"
                        );

        if (requestId == null) {

            requestId = "unknown";
        }

        exchange.getResponse()
                .setStatusCode(
                        HttpStatus.BAD_GATEWAY
                );

        exchange.getResponse()
                .getHeaders()
                .setContentType(
                        MediaType.APPLICATION_JSON
                );

        ErrorResponse response =
                new ErrorResponse(
                        Instant.now().toString(),
                        502,
                        "BAD_GATEWAY",
                        "Gateway request failed",
                        requestId
                );

        try {

            byte[] bytes =
                    objectMapper
                            .writeValueAsString(
                                    response
                            )
                            .getBytes(
                                    StandardCharsets.UTF_8
                            );

            return exchange.getResponse()
                    .writeWith(
                            Mono.just(
                                    exchange
                                            .getResponse()
                                            .bufferFactory()
                                            .wrap(bytes)
                            )
                    );

        } catch (Exception serializationError) {

            log.error(
                    "Unable to serialize gateway error",
                    serializationError
            );

            return exchange.getResponse()
                    .setComplete();
        }
    }

    @Override
    public int getOrder() {

        return Ordered.HIGHEST_PRECEDENCE;
    }

    /**
     * Standard gateway error response.
     */
    private record ErrorResponse(
            String timestamp,
            int status,
            String error,
            String message,
            String requestId
    ) {
    }
}