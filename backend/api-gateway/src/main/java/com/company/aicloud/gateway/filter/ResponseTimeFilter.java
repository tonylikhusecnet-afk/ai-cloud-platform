package com.company.aicloud.gateway.filter;

import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;

import org.springframework.core.Ordered;

import org.springframework.stereotype.Component;

import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

/**
 * Response time filter.
 *
 * <p>
 * Measures the total time spent processing
 * a request through the gateway.
 */
@Component
public class ResponseTimeFilter
        implements GlobalFilter, Ordered {

    private static final String RESPONSE_TIME =
            "X-Response-Time";

    @Override
    public Mono<Void> filter(
            ServerWebExchange exchange,
            GatewayFilterChain chain) {

        long start =
                System.nanoTime();

        return chain
                .filter(exchange)
                .doFinally(signal -> {

                    long duration =
                            System.nanoTime()
                                    - start;

                    long milliseconds =
                            duration / 1_000_000;

                    exchange.getResponse()
                            .getHeaders()
                            .set(
                                    RESPONSE_TIME,
                                    milliseconds + "ms"
                            );
                });
    }

    @Override
    public int getOrder() {

        return Ordered.LOWEST_PRECEDENCE;
    }
}