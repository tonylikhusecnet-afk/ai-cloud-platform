package com.company.aicloud.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Gateway route configuration.
 *
 * <p>
 * Defines the routes from the external API Gateway
 * to internal microservices.
 *
 * <pre>
 *
 * Client
 *   |
 *   v
 * API Gateway :8080
 *   |
 *   +-- /api/documents/** --> Document Service :8081
 *   |
 *   +-- /api/rag/**       --> RAG Service :8082
 *   |
 *   +-- /api/ocr/**       --> OCR Service :8000
 *   |
 *   +-- /api/embeddings/** --> Embedding Service :8000
 *   |
 *   +-- /api/llm/**       --> LLM Service :8000
 *
 * </pre>
 */
@Configuration
public class GatewayConfig {

    /**
     * Configure application routes.
     *
     * @param builder RouteLocator builder
     * @return configured RouteLocator
     */
    @Bean
    public RouteLocator customRouteLocator(
            RouteLocatorBuilder builder) {

        return builder.routes()

                /*
                 * Document Service
                 *
                 * External:
                 *   /api/documents/**
                 *
                 * Internal:
                 *   http://document-service:8081/**
                 */
                .route(
                        "document-service",
                        route -> route
                                .path("/api/documents/**")
                                .filters(
                                        filter -> filter
                                                .stripPrefix(2)
                                                .addRequestHeader(
                                                        "X-Gateway",
                                                        "api-gateway"
                                                )
                                )
                                .uri(
                                        "http://document-service:8081"
                                )
                )

                /*
                 * RAG Service
                 */
                .route(
                        "rag-service",
                        route -> route
                                .path("/api/rag/**")
                                .filters(
                                        filter -> filter
                                                .stripPrefix(2)
                                                .addRequestHeader(
                                                        "X-Gateway",
                                                        "api-gateway"
                                                )
                                )
                                .uri(
                                        "http://rag-service:8082"
                                )
                )

                /*
                 * OCR AI Service
                 */
                .route(
                        "ocr-service",
                        route -> route
                                .path("/api/ocr/**")
                                .filters(
                                        filter -> filter
                                                .stripPrefix(2)
                                                .addRequestHeader(
                                                        "X-Gateway",
                                                        "api-gateway"
                                                )
                                )
                                .uri(
                                        "http://ocr-service:8000"
                                )
                )

                /*
                 * Embedding AI Service
                 */
                .route(
                        "embedding-service",
                        route -> route
                                .path("/api/embeddings/**")
                                .filters(
                                        filter -> filter
                                                .stripPrefix(2)
                                                .addRequestHeader(
                                                        "X-Gateway",
                                                        "api-gateway"
                                                )
                                )
                                .uri(
                                        "http://embedding-service:8000"
                                )
                )

                /*
                 * LLM AI Service
                 */
                .route(
                        "llm-service",
                        route -> route
                                .path("/api/llm/**")
                                .filters(
                                        filter -> filter
                                                .stripPrefix(2)
                                                .addRequestHeader(
                                                        "X-Gateway",
                                                        "api-gateway"
                                                )
                                )
                                .uri(
                                        "http://llm-service:8000"
                                )
                )

                .build();
    }
}