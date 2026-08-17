package com.company.aicloud.gateway.exception;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.core.annotation.Order;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

/**
 * Global exception handler for the API Gateway.
 *
 * <p>
 * Converts application exceptions into a consistent
 * JSON response format.
 *
 * <p>
 * Example response:
 *
 * <pre>
 * {
 *   "timestamp": "2026-08-17T10:15:30Z",
 *   "status": 401,
 *   "error": "UNAUTHORIZED",
 *   "message": "Authentication is required",
 *   "path": "/api/documents",
 *   "requestId": "7e8f..."
 * }
 * </pre>
 */
@RestControllerAdvice
@Order(-2)
public class GlobalExceptionHandler {

    private static final Logger log =
            LoggerFactory.getLogger(
                    GlobalExceptionHandler.class
            );

    /**
     * Handle custom GatewayException.
     *
     * @param exception gateway exception
     * @param exchange current web exchange
     * @return reactive HTTP response
     */
    @ExceptionHandler(GatewayException.class)
    public Mono<ResponseEntity<Map<String, Object>>>
    handleGatewayException(
            GatewayException exception,
            ServerWebExchange exchange) {

        log.warn(
                "Gateway exception: code={}, status={}, message={}, path={}",
                exception.getErrorCode(),
                exception.getStatus().value(),
                exception.getMessage(),
                exchange.getRequest()
                        .getURI()
                        .getPath()
        );

        return Mono.just(
                buildResponse(
                        exception.getStatus(),
                        exception.getErrorCode(),
                        exception.getMessage(),
                        exchange
                )
        );
    }

    /**
     * Handle illegal arguments.
     *
     * @param exception exception
     * @param exchange current web exchange
     * @return HTTP 400 response
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public Mono<ResponseEntity<Map<String, Object>>>
    handleIllegalArgumentException(
            IllegalArgumentException exception,
            ServerWebExchange exchange) {

        log.warn(
                "Invalid gateway request: {}",
                exception.getMessage()
        );

        return Mono.just(
                buildResponse(
                        HttpStatus.BAD_REQUEST,
                        "BAD_REQUEST",
                        exception.getMessage(),
                        exchange
                )
        );
    }

    /**
     * Handle unexpected exceptions.
     *
     * <p>
     * Internal exception details are not returned to
     * the client for security reasons.
     *
     * @param exception exception
     * @param exchange current web exchange
     * @return HTTP 500 response
     */
    @ExceptionHandler(Exception.class)
    public Mono<ResponseEntity<Map<String, Object>>>
    handleGenericException(
            Exception exception,
            ServerWebExchange exchange) {

        log.error(
                "Unexpected API Gateway exception",
                exception
        );

        return Mono.just(
                buildResponse(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "INTERNAL_SERVER_ERROR",
                        "An unexpected error occurred",
                        exchange
                )
        );
    }

    /**
     * Build standardized error response.
     */
    private ResponseEntity<Map<String, Object>>
    buildResponse(
            HttpStatus status,
            String errorCode,
            String message,
            ServerWebExchange exchange) {

        String path =
                exchange.getRequest()
                        .getURI()
                        .getPath();

        String requestId =
                exchange.getRequest()
                        .getHeaders()
                        .getFirst(
                                "X-Request-ID"
                        );

        if (requestId == null
                || requestId.isBlank()) {

            requestId = "unknown";
        }

        Map<String, Object> body =
                new LinkedHashMap<>();

        body.put(
                "timestamp",
                Instant.now().toString()
        );

        body.put(
                "status",
                status.value()
        );

        body.put(
                "error",
                errorCode
        );

        body.put(
                "message",
                message
        );

        body.put(
                "path",
                path
        );

        body.put(
                "requestId",
                requestId
        );

        return ResponseEntity
                .status(status)
                .body(body);
    }
}