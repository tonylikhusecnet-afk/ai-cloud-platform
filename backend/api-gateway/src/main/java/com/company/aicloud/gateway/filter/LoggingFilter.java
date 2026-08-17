package com.company.aicloud.gateway.filter;

import java.time.Instant;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;

import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

/**
 * Global request/response logging filter.
 *
 * <p>
 * Logs:
 * <ul>
 *     <li>HTTP method</li>
 *     <li>Request path</li>
 *     <li>Request ID</li>
 *     <li>Response status</li>
 *     <li>Total request duration</li>
 * </ul>
 */
@Component
public class LoggingFilter implements GlobalFilter, Ordered {

    private static final Logger log =
            LoggerFactory.getLogger(LoggingFilter.class);

    private static final String REQUEST_ID =
            "X-Request-ID";

    @Override
    public Mono<Void> filter(
            ServerWebExchange exchange,
            org.springframework.cloud.gateway.filter.GatewayFilterChain chain) {

        ServerHttpRequest request =
                exchange.getRequest();

        String method =
                request.getMethod() != null
                        ? request.getMethod().name()
                        : "UNKNOWN";

        String path =
                request.getURI().getPath();

        String requestId =
                request.getHeaders()
                        .getFirst(REQUEST_ID);

        if (requestId == null || requestId.isBlank()) {
            requestId = UUID.randomUUID().toString();
        }

        String finalRequestId = requestId;

        long startTime =
                System.currentTimeMillis();

        Instant startTimestamp =
                Instant.now();

        log.info(
                "Gateway request started: requestId={}, method={}, path={}, timestamp={}",
                finalRequestId,
                method,
                path,
                startTimestamp
        );

        ServerWebExchange mutatedExchange =
                exchange.mutate()
                        .request(
                                request.mutate()
                                        .header(
                                                REQUEST_ID,
                                                finalRequestId
                                        )
                                        .build()
                        )
                        .build();

        return chain
                .filter(mutatedExchange)
                .doOnSuccess(
                        result -> {

                            long duration =
                                    System.currentTimeMillis()
                                            - startTime;

                            Integer status =
                                    mutatedExchange
                                            .getResponse()
                                            .getStatusCode()
                                            != null
                                            ? mutatedExchange
                                            .getResponse()
                                            .getStatusCode()
                                            .value()
                                            : null;

                            log.info(
                                    "Gateway request completed: requestId={}, method={}, path={}, status={}, durationMs={}",
                                    finalRequestId,
                                    method,
                                    path,
                                    status,
                                    duration
                            );
                        }
                )
                .doOnError(
                        error -> {

                            long duration =
                                    System.currentTimeMillis()
                                            - startTime;

                            log.error(
                                    "Gateway request failed: requestId={}, method={}, path={}, durationMs={}, error={}",
                                    finalRequestId,
                                    method,
                                    path,
                                    duration,
                                    error.getMessage()
                            );
                        }
                );
    }

    @Override
    public int getOrder() {

        return Ordered.LOWEST_PRECEDENCE - 100;
    }
}