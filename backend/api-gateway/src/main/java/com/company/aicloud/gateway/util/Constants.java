package com.company.aicloud.gateway.util;

/**
 * Central application constants for the API Gateway.
 *
 * <p>
 * Keeping commonly used header names, paths, JWT claim names,
 * and service identifiers in one place avoids duplicated
 * string literals throughout the application.
 */
public final class Constants {

    /**
     * Private constructor.
     *
     * <p>
     * This class contains only constants and should not
     * be instantiated.
     */
    private Constants() {
        throw new UnsupportedOperationException(
                "Constants class cannot be instantiated"
        );
    }

    // ============================================================
    // HTTP Headers
    // ============================================================

    /**
     * Authorization HTTP header.
     */
    public static final String AUTHORIZATION =
            "Authorization";

    /**
     * Bearer authentication prefix.
     */
    public static final String BEARER_PREFIX =
            "Bearer ";

    /**
     * Request correlation ID.
     */
    public static final String REQUEST_ID =
            "X-Request-ID";

    /**
     * Gateway identification header.
     */
    public static final String GATEWAY_HEADER =
            "X-Gateway";

    /**
     * User ID propagated to downstream services.
     */
    public static final String USER_ID_HEADER =
            "X-User-ID";

    /**
     * Username propagated to downstream services.
     */
    public static final String USERNAME_HEADER =
            "X-Username";

    /**
     * User roles propagated to downstream services.
     */
    public static final String USER_ROLES_HEADER =
            "X-User-Roles";

    /**
     * Response processing time.
     */
    public static final String RESPONSE_TIME_HEADER =
            "X-Response-Time";

    // ============================================================
    // JWT Claims
    // ============================================================

    /**
     * JWT subject claim.
     *
     * <p>
     * Normally contains the authenticated user's unique ID.
     */
    public static final String JWT_SUBJECT =
            "sub";

    /**
     * JWT issuer claim.
     */
    public static final String JWT_ISSUER =
            "iss";

    /**
     * JWT audience claim.
     */
    public static final String JWT_AUDIENCE =
            "aud";

    /**
     * JWT expiration claim.
     */
    public static final String JWT_EXPIRATION =
            "exp";

    /**
     * JWT issued-at claim.
     */
    public static final String JWT_ISSUED_AT =
            "iat";

    /**
     * JWT user ID claim.
     */
    public static final String JWT_USER_ID =
            "userId";

    /**
     * JWT username claim.
     */
    public static final String JWT_USERNAME =
            "username";

    /**
     * JWT roles claim.
     */
    public static final String JWT_ROLES =
            "roles";

    /**
     * JWT permissions claim.
     */
    public static final String JWT_PERMISSIONS =
            "permissions";

    // ============================================================
    // API Paths
    // ============================================================

    /**
     * Base API path.
     */
    public static final String API_PREFIX =
            "/api";

    /**
     * Document service path.
     */
    public static final String DOCUMENTS_PATH =
            "/api/documents";

    /**
     * RAG service path.
     */
    public static final String RAG_PATH =
            "/api/rag";

    /**
     * OCR service path.
     */
    public static final String OCR_PATH =
            "/api/ocr";

    /**
     * Embedding service path.
     */
    public static final String EMBEDDINGS_PATH =
            "/api/embeddings";

    /**
     * LLM service path.
     */
    public static final String LLM_PATH =
            "/api/llm";

    // ============================================================
    // Public Endpoints
    // ============================================================

    /**
     * Root endpoint.
     */
    public static final String ROOT_PATH =
            "/";

    /**
     * Actuator health endpoint.
     */
    public static final String HEALTH_PATH =
            "/actuator/health";

    /**
     * Actuator info endpoint.
     */
    public static final String INFO_PATH =
            "/actuator/info";

    /**
     * Swagger UI.
     */
    public static final String SWAGGER_UI_PATH =
            "/swagger-ui";

    /**
     * OpenAPI documentation.
     */
    public static final String OPENAPI_PATH =
            "/v3/api-docs";

    // ============================================================
    // Error Codes
    // ============================================================

    /**
     * Bad request.
     */
    public static final String ERROR_BAD_REQUEST =
            "BAD_REQUEST";

    /**
     * Unauthorized.
     */
    public static final String ERROR_UNAUTHORIZED =
            "UNAUTHORIZED";

    /**
     * Forbidden.
     */
    public static final String ERROR_FORBIDDEN =
            "FORBIDDEN";

    /**
     * Resource not found.
     */
    public static final String ERROR_NOT_FOUND =
            "NOT_FOUND";

    /**
     * Rate limit exceeded.
     */
    public static final String ERROR_RATE_LIMIT =
            "RATE_LIMIT_EXCEEDED";

    /**
     * Bad gateway.
     */
    public static final String ERROR_BAD_GATEWAY =
            "BAD_GATEWAY";

    /**
     * Service unavailable.
     */
    public static final String ERROR_SERVICE_UNAVAILABLE =
            "SERVICE_UNAVAILABLE";

    /**
     * Internal server error.
     */
    public static final String ERROR_INTERNAL_SERVER =
            "INTERNAL_SERVER_ERROR";

    // ============================================================
    // Service Names
    // ============================================================

    /**
     * Document service.
     */
    public static final String DOCUMENT_SERVICE =
            "document-service";

    /**
     * RAG service.
     */
    public static final String RAG_SERVICE =
            "rag-service";

    /**
     * OCR service.
     */
    public static final String OCR_SERVICE =
            "ocr-service";

    /**
     * Embedding service.
     */
    public static final String EMBEDDING_SERVICE =
            "embedding-service";

    /**
     * LLM service.
     */
    public static final String LLM_SERVICE =
            "llm-service";

    /**
     * API Gateway.
     */
    public static final String API_GATEWAY =
            "api-gateway";

    // ============================================================
    // Default Values
    // ============================================================

    /**
     * Default request ID when no request ID is available.
     */
    public static final String UNKNOWN_REQUEST_ID =
            "unknown";

    /**
     * Default username.
     */
    public static final String UNKNOWN_USER =
            "unknown";

    /**
     * Default role.
     */
    public static final String DEFAULT_ROLE =
            "USER";

    /**
     * Default JWT expiration in milliseconds.
     *
     * <p>
     * One hour.
     */
    public static final long DEFAULT_JWT_EXPIRATION_MS =
            60 * 60 * 1000L;

    /**
     * Minimum recommended HMAC secret length.
     *
     * <p>
     * 256 bits = 32 bytes.
     */
    public static final int MIN_JWT_SECRET_LENGTH =
            32;
}