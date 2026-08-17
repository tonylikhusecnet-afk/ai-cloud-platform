package com.company.aicloud.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;

import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;

import org.springframework.security.config.web.server.ServerHttpSecurity;

import org.springframework.security.web.server.SecurityWebFilterChain;

import reactor.core.publisher.Mono;

/**
 * Spring Security configuration for the API Gateway.
 *
 * <p>
 * Public endpoints:
 *
 * <ul>
 *     <li>/</li>
 *     <li>/actuator/health</li>
 *     <li>/actuator/info</li>
 *     <li>/swagger-ui/**</li>
 *     <li>/v3/api-docs/**</li>
 * </ul>
 *
 * <p>
 * All other API endpoints require authentication.
 */
@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    /**
     * Configure Spring Security for WebFlux.
     *
     * @param http ServerHttpSecurity
     * @return security filter chain
     */
    @Bean
    public SecurityWebFilterChain securityWebFilterChain(
            ServerHttpSecurity http) {

        return http

                /*
                 * CSRF is normally disabled for a stateless
                 * REST API / API Gateway.
                 */
                .csrf(
                        ServerHttpSecurity.CsrfSpec::disable
                )

                /*
                 * Form login is not appropriate for an API Gateway.
                 */
                .formLogin(
                        ServerHttpSecurity.FormLoginSpec::disable
                )

                /*
                 * HTTP Basic is disabled.
                 */
                .httpBasic(
                        ServerHttpSecurity.HttpBasicSpec::disable
                )

                /*
                 * Define authorization rules.
                 */
                .authorizeExchange(
                        exchanges -> exchanges

                                /*
                                 * Application information.
                                 */
                                .pathMatchers("/")
                                .permitAll()

                                /*
                                 * Health checks.
                                 */
                                .pathMatchers(
                                        "/actuator/health",
                                        "/actuator/health/**",
                                        "/actuator/info"
                                )
                                .permitAll()

                                /*
                                 * Swagger/OpenAPI.
                                 */
                                .pathMatchers(
                                        "/swagger-ui.html",
                                        "/swagger-ui/**",
                                        "/v3/api-docs/**",
                                        "/webjars/**"
                                )
                                .permitAll()

                                /*
                                 * CORS preflight.
                                 */
                                .pathMatchers(
                                        HttpMethod.OPTIONS,
                                        "/**"
                                )
                                .permitAll()

                                /*
                                 * Everything else requires authentication.
                                 */
                                .pathMatchers("/api/**")
                                .authenticated()

                                /*
                                 * Other endpoints require authentication.
                                 */
                                .anyExchange()
                                .authenticated()
                )

                /*
                 * Return HTTP 401 for unauthenticated requests.
                 */
                .exceptionHandling(
                        exceptions -> exceptions
                                .authenticationEntryPoint(
                                        (exchange, exception) -> {

                                            exchange
                                                    .getResponse()
                                                    .setStatusCode(
                                                            HttpStatus.UNAUTHORIZED
                                                    );

                                            return exchange
                                                    .getResponse()
                                                    .setComplete();
                                        }
                                )
                                .accessDeniedHandler(
                                        (exchange, exception) -> {

                                            exchange
                                                    .getResponse()
                                                    .setStatusCode(
                                                            HttpStatus.FORBIDDEN
                                                    );

                                            return exchange
                                                    .getResponse()
                                                    .setComplete();
                                        }
                                )
                )

                .build();
    }
}