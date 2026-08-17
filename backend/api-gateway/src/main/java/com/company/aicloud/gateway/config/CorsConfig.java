package com.company.aicloud.gateway.config;

import java.util.Arrays;
import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.web.cors.CorsConfiguration;

import org.springframework.web.cors.reactive.CorsWebFilter;

import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

/**
 * Global CORS configuration.
 *
 * <p>
 * Allows the React frontend to communicate with
 * the Spring Cloud Gateway.
 *
 * <p>
 * Development:
 *
 * <pre>
 * http://localhost:3000
 * http://localhost:5173
 * </pre>
 *
 * <p>
 * Production origins should be configured through
 * environment variables or application configuration.
 */
@Configuration
public class CorsConfig {

    /**
     * Configure global CORS.
     *
     * @return CorsWebFilter
     */
    @Bean
    public CorsWebFilter corsWebFilter() {

        CorsConfiguration configuration =
                new CorsConfiguration();

        /*
         * Allowed frontend origins.
         */
        configuration.setAllowedOrigins(
                Arrays.asList(
                        "http://localhost:3000",
                        "http://localhost:5173"
                )
        );

        /*
         * HTTP methods.
         */
        configuration.setAllowedMethods(
                Arrays.asList(
                        "GET",
                        "POST",
                        "PUT",
                        "PATCH",
                        "DELETE",
                        "OPTIONS"
                )
        );

        /*
         * Request headers.
         */
        configuration.setAllowedHeaders(
                List.of("*")
        );

        /*
         * Response headers exposed to browser.
         */
        configuration.setExposedHeaders(
                Arrays.asList(
                        "Authorization",
                        "X-Request-ID",
                        "X-Response-Time"
                )
        );

        /*
         * Allow cookies / Authorization headers.
         */
        configuration.setAllowCredentials(
                true
        );

        /*
         * Cache CORS preflight response.
         */
        configuration.setMaxAge(
                3600L
        );

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration(
                "/**",
                configuration
        );

        return new CorsWebFilter(source);
    }
}