package com.company.aicloud.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * AI Cloud Platform - API Gateway
 *
 * <p>
 * Main entry point for the Spring Cloud Gateway application.
 * </p>
 *
 * <p>
 * The API Gateway is responsible for:
 * </p>
 *
 * <ul>
 *     <li>Routing external API requests to backend microservices</li>
 *     <li>Authentication and authorization</li>
 *     <li>Request/response filtering</li>
 *     <li>CORS handling</li>
 *     <li>Rate limiting</li>
 *     <li>Request tracing</li>
 *     <li>Centralized API entry point</li>
 * </ul>
 *
 * <p>
 * Example architecture:
 * </p>
 *
 * <pre>
 *
 *                    React Frontend
 *                          |
 *                          v
 *                  +---------------+
 *                  |  API Gateway  |
 *                  | Spring Cloud  |
 *                  |    Gateway    |
 *                  +-------+-------+
 *                          |
 *          +---------------+----------------+
 *          |               |                |
 *          v               v                v
 *   Document Service   RAG Service    Authentication
 *          |               |
 *          |               +----------------+
 *          |                                |
 *          v                                v
 *       OCR Service                  Embedding Service
 *                                           |
 *                                           v
 *                                      LLM Service
 *
 * </pre>
 *
 * @author AI Cloud Team
 * @version 1.0.0
 */
@SpringBootApplication
public class ApiGatewayApplication {

    /**
     * Application entry point.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {

        SpringApplication.run(
                ApiGatewayApplication.class,
                args
        );
    }
}