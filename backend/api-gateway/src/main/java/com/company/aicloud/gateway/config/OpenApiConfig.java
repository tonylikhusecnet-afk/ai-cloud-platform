package com.company.aicloud.gateway.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI / Swagger configuration.
 */
@Configuration
public class OpenApiConfig {

    /**
     * Configure OpenAPI documentation.
     *
     * @return OpenAPI configuration
     */
    @Bean
    public OpenAPI customOpenAPI() {

        return new OpenAPI()

                /*
                 * API information.
                 */
                .info(
                        new Info()
                                .title(
                                        "AI Cloud Platform API"
                                )
                                .description(
                                        """
                                        Enterprise AI Cloud Platform API Gateway.

                                        This API provides a unified entry point
                                        for document processing, OCR, RAG,
                                        embedding generation and LLM services.
                                        """
                                )
                                .version(
                                        "1.0.0"
                                )
                                .contact(
                                        new Contact()
                                                .name(
                                                        "AI Cloud Team"
                                                )
                                                .email(
                                                        "support@company.com"
                                                )
                                )
                                .license(
                                        new License()
                                                .name(
                                                        "Internal Use"
                                                )
                                )
                )

                /*
                 * JWT authentication.
                 */
                .components(
                        new Components()
                                .addSecuritySchemes(
                                        "bearerAuth",
                                        new SecurityScheme()
                                                .name(
                                                        "Authorization"
                                                )
                                                .type(
                                                        SecurityScheme
                                                                .Type
                                                                .HTTP
                                                )
                                                .scheme(
                                                        "bearer"
                                                )
                                                .bearerFormat(
                                                        "JWT"
                                                )
                                )
                )

                /*
                 * Apply JWT security requirement
                 * to protected API operations.
                 */
                .addSecurityItem(
                        new SecurityRequirement()
                                .addList(
                                        "bearerAuth"
                                )
                );
    }
}