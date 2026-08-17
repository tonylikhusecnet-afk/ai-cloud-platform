package com.company.aicloud.gateway.filter;

import java.util.UUID;

import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;

import org.springframework.core.Ordered;

import org.springframework.http.HttpHeaders;

import org.springframework.stereotype.Component;

import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

/**
 * Request ID filter.
 *
 * <p>
 * Generates a unique request ID if the client
 * does not provide one.
 *
 * <p>
 * The request ID is added to:
 *
 * <ul>
 *     <li>Incoming request</li>
 *     <li>Outgoing response</li>
 *     <li>Downstream service request</li>
 * </ul>
 */
@Component
public class RequestIdFilter
        implements GlobalFilter, Ordered {

    private static final String REQUEST_ID =
            "X-Request-ID";

    @Override
    public Mono<Void> filter(
            ServerWebExchange exchange,
            GatewayFilterChain chain) {

        String requestId =
                exchange.getRequest()
                        .getHeaders()
                        .getFirst(
                                REQUEST_ID
                        );

        /*
         * Generate ID when it doesn't exist.
         */
        if (requestId == null
                || requestId.isBlank()) {

            requestId =
                    UUID.randomUUID()
                            .toString();
        }

        /*
         * Add request ID to response.
         */
        exchange.getResponse()
                .getHeaders()
                .set(
                        REQUEST_ID,
                        requestId
                );

        /*
         * Add request ID to downstream request.
         */
        ServerWebExchange mutatedExchange =
                exchange.mutate()
                        .request(
                                exchange.getRequest()
                                        .mutate()
                                        .header(
                                                REQUEST_ID,
                                                requestId
                                        )
                                        .build()
                        )
                        .build();

        return chain.filter(
                mutatedExchange
        );
    }

    @Override
    public int getOrder() {

        return Ordered.HIGHEST_PRECEDENCE;
    }
}