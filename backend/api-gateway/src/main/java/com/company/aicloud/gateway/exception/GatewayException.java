package com.company.aicloud.gateway.exception;

import org.springframework.http.HttpStatus;

/**
 * Custom exception used by the API Gateway.
 *
 * <p>
 * This exception represents application-level gateway errors
 * such as invalid requests, authentication failures,
 * downstream service failures, and configuration errors.
 */
public class GatewayException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * HTTP status associated with this exception.
     */
    private final HttpStatus status;

    /**
     * Application-specific error code.
     */
    private final String errorCode;

    /**
     * Create a GatewayException with status, error code,
     * and message.
     *
     * @param status HTTP status
     * @param errorCode application error code
     * @param message error message
     */
    public GatewayException(
            HttpStatus status,
            String errorCode,
            String message) {

        super(message);

        this.status = status;
        this.errorCode = errorCode;
    }

    /**
     * Create a GatewayException with status,
     * error code, message, and cause.
     *
     * @param status HTTP status
     * @param errorCode application error code
     * @param message error message
     * @param cause original exception
     */
    public GatewayException(
            HttpStatus status,
            String errorCode,
            String message,
            Throwable cause) {

        super(message, cause);

        this.status = status;
        this.errorCode = errorCode;
    }

    /**
     * Get HTTP status.
     *
     * @return HTTP status
     */
    public HttpStatus getStatus() {
        return status;
    }

    /**
     * Get application error code.
     *
     * @return error code
     */
    public String getErrorCode() {
        return errorCode;
    }

    /**
     * Create a bad request exception.
     *
     * @param message error message
     * @return GatewayException
     */
    public static GatewayException badRequest(
            String message) {

        return new GatewayException(
                HttpStatus.BAD_REQUEST,
                "BAD_REQUEST",
                message
        );
    }

    /**
     * Create an unauthorized exception.
     *
     * @param message error message
     * @return GatewayException
     */
    public static GatewayException unauthorized(
            String message) {

        return new GatewayException(
                HttpStatus.UNAUTHORIZED,
                "UNAUTHORIZED",
                message
        );
    }

    /**
     * Create a forbidden exception.
     *
     * @param message error message
     * @return GatewayException
     */
    public static GatewayException forbidden(
            String message) {

        return new GatewayException(
                HttpStatus.FORBIDDEN,
                "FORBIDDEN",
                message
        );
    }

    /**
     * Create a not-found exception.
     *
     * @param message error message
     * @return GatewayException
     */
    public static GatewayException notFound(
            String message) {

        return new GatewayException(
                HttpStatus.NOT_FOUND,
                "NOT_FOUND",
                message
        );
    }

    /**
     * Create a rate-limit exception.
     *
     * @param message error message
     * @return GatewayException
     */
    public static GatewayException tooManyRequests(
            String message) {

        return new GatewayException(
                HttpStatus.TOO_MANY_REQUESTS,
                "RATE_LIMIT_EXCEEDED",
                message
        );
    }

    /**
     * Create a downstream service exception.
     *
     * @param message error message
     * @param cause original exception
     * @return GatewayException
     */
    public static GatewayException badGateway(
            String message,
            Throwable cause) {

        return new GatewayException(
                HttpStatus.BAD_GATEWAY,
                "BAD_GATEWAY",
                message,
                cause
        );
    }

    /**
     * Create a service unavailable exception.
     *
     * @param message error message
     * @return GatewayException
     */
    public static GatewayException serviceUnavailable(
            String message) {

        return new GatewayException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "SERVICE_UNAVAILABLE",
                message
        );
    }

    /**
     * Create an internal server error.
     *
     * @param message error message
     * @param cause original exception
     * @return GatewayException
     */
    public static GatewayException internalServerError(
            String message,
            Throwable cause) {

        return new GatewayException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "INTERNAL_SERVER_ERROR",
                message,
                cause
        );
    }
}