package com.company.aicloud.gateway;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;

import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.http.HttpHeaders;

import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class SecurityTests {

    @Autowired
    private WebTestClient webTestClient;

    @Test
    @DisplayName("Actuator health should be public")
    void actuatorHealthShouldBeAccessible() {

        webTestClient
                .get()
                .uri("/actuator/health")
                .exchange()
                .expectStatus()
                .isOk();

    }

    @Test
    @DisplayName("Protected API without JWT")
    void protectedEndpointWithoutToken() {

        webTestClient
                .get()
                .uri("/api/documents")
                .exchange()
                .expectStatus()
                .isUnauthorized();

    }

    @Test
    @DisplayName("Protected API with invalid JWT")
    void invalidJwtShouldFail() {

        webTestClient
                .get()
                .uri("/api/documents")
                .header(
                        HttpHeaders.AUTHORIZATION,
                        "Bearer invalid.jwt.token"
                )
                .exchange()
                .expectStatus()
                .isUnauthorized();

    }

    @Test
    @DisplayName("OPTIONS request for CORS")
    void corsOptionsShouldPass() {

        webTestClient
                .options()
                .uri("/api/documents")
                .header("Origin", "http://localhost:3000")
                .header("Access-Control-Request-Method", "GET")
                .exchange()
                .expectStatus()
                .isOk();

    }

}