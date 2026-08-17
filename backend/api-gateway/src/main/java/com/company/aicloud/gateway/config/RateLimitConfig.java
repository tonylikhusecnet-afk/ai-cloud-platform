package com.company.aicloud.gateway.config;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.server.reactive.ServerHttpRequest;

import reactor.core.publisher.Mono;

/**
 * Rate limiting configuration.
 *
 * <p>
 * Uses the client's IP address as the default
 * rate-limit key.
 *
 * <p>
 * Redis is used by Spring Cloud Gateway to store
 * rate-limit state.
 */
@Configuration
public class RateLimitConfig {

    /**
     * Resolve the rate-limit key from the client's IP address.
     *
     * @return KeyResolver
     */
    @Bean
    public KeyResolver ipKeyResolver() {

        return exchange -> {

            ServerHttpRequest request =
                    exchange.getRequest();

            String forwardedFor =
                    request.getHeaders()
                            .getFirst(
                                    "X-Forwarded-For"
                            );

            if (
                    forwardedFor != null
                    && !forwardedFor.isBlank()
            ) {

                String firstIp =
                        forwardedFor
                                .split(",")[0]
                                .trim();

                return Mono.just(firstIp);
            }

            if (
                    request.getRemoteAddress()
                    != null
                    && request.getRemoteAddress()
                            .getAddress()
                            != null
            ) {

                String ip =
                        request
                                .getRemoteAddress()
                                .getAddress()
                                .getHostAddress();

                return Mono.just(ip);
            }

            return Mono.just(
                    "unknown-client"
            );
        };
    }

    /**
     * Resolve rate limit based on authenticated
     * user ID when available.
     *
     * <p>
     * This can be used later when JWT authentication
     * is enabled.
     *
     * @return KeyResolver
     */
    @Bean
    public KeyResolver userKeyResolver() {

        return exchange -> {

            Object principal =
                    exchange.getPrincipal()
                            .blockOptional()
                            .orElse(null);

            if (principal != null) {

                return Mono.just(
                        principal.getName()
                );
            }

            return Mono.just(
                    "anonymous"
            );
        };
    }
}