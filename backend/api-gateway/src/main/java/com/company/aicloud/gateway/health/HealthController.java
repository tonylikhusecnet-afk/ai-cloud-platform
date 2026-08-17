package com.company.aicloud.gateway.health;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Health Controller for the API Gateway.
 *
 * <p>
 * Provides lightweight health and readiness endpoints
 * for:
 *
 * <ul>
 *     <li>Kubernetes probes</li>
 *     <li>Docker health checks</li>
 *     <li>Load balancers</li>
 *     <li>Monitoring systems</li>
 *     <li>Development testing</li>
 * </ul>
 *
 * <p>
 * Endpoints:
 *
 * <pre>
 * GET /health
 * GET /health/live
 * GET /health/ready
 * GET /health/info
 * </pre>
 */
@RestController
@RequestMapping("/health")
public class HealthController {

    /**
     * Application name.
     */
    private final String applicationName;

    /**
     * Application version.
     */
    private final String applicationVersion;

    /**
     * Application environment.
     */
    private final String environment;

    /**
     * HealthController constructor.
     *
     * @param applicationName application name
     * @param applicationVersion application version
     * @param environment active environment
     */
    public HealthController(
            @Value(
                    "${spring.application.name:api-gateway}"
            )
            String applicationName,

            @Value(
                    "${application.version:1.0.0}"
            )
            String applicationVersion,

            @Value(
                    "${spring.profiles.active:default}"
            )
            String environment) {

        this.applicationName =
                applicationName;

        this.applicationVersion =
                applicationVersion;

        this.environment =
                environment;
    }

    /**
     * Basic application health endpoint.
     *
     * <p>
     * Used to determine whether the Gateway
     * application process is running.
     *
     * @return health response
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>>
    health() {

        Map<String, Object> response =
                new LinkedHashMap<>();

        response.put(
                "status",
                "UP"
        );

        response.put(
                "service",
                applicationName
        );

        response.put(
                "version",
                applicationVersion
        );

        response.put(
                "environment",
                environment
        );

        response.put(
                "timestamp",
                Instant.now().toString()
        );

        return ResponseEntity.ok(
                response
        );
    }

    /**
     * Kubernetes liveness probe.
     *
     * <p>
     * Liveness answers:
     *
     * <blockquote>
     * Is the application process alive?
     * </blockquote>
     *
     * <p>
     * If this endpoint fails repeatedly,
     * Kubernetes may restart the container.
     *
     * @return liveness response
     */
    @GetMapping("/live")
    public ResponseEntity<Map<String, Object>>
    live() {

        Map<String, Object> response =
                new LinkedHashMap<>();

        response.put(
                "status",
                "UP"
        );

        response.put(
                "service",
                applicationName
        );

        response.put(
                "check",
                "liveness"
        );

        response.put(
                "timestamp",
                Instant.now().toString()
        );

        return ResponseEntity.ok(
                response
        );
    }

    /**
     * Kubernetes readiness probe.
     *
     * <p>
     * Readiness answers:
     *
     * <blockquote>
     * Is the application ready to receive traffic?
     * </blockquote>
     *
     * <p>
     * This endpoint can later be extended to check
     * dependencies such as:
     *
     * <ul>
     *     <li>PostgreSQL</li>
     *     <li>Redis</li>
     *     <li>Kafka</li>
     *     <li>Service discovery</li>
     *     <li>Downstream AI services</li>
     * </ul>
     *
     * @return readiness response
     */
    @GetMapping("/ready")
    public ResponseEntity<Map<String, Object>>
    ready() {

        Map<String, Object> response =
                new LinkedHashMap<>();

        response.put(
                "status",
                "UP"
        );

        response.put(
                "service",
                applicationName
        );

        response.put(
                "check",
                "readiness"
        );

        response.put(
                "timestamp",
                Instant.now().toString()
        );

        return ResponseEntity.ok(
                response
        );
    }

    /**
     * Detailed application information.
     *
     * @return application information
     */
    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>>
    info() {

        Map<String, Object> response =
                new LinkedHashMap<>();

        response.put(
                "service",
                applicationName
        );

        response.put(
                "version",
                applicationVersion
        );

        response.put(
                "environment",
                environment
        );

        response.put(
                "javaVersion",
                System.getProperty(
                        "java.version"
                )
        );

        response.put(
                "javaVendor",
                System.getProperty(
                        "java.vendor"
                )
        );

        response.put(
                "operatingSystem",
                System.getProperty(
                        "os.name"
                )
        );

        response.put(
                "architecture",
                System.getProperty(
                        "os.arch"
                )
        );

        response.put(
                "timestamp",
                Instant.now().toString()
        );

        return ResponseEntity.ok(
                response
        );
    }
}