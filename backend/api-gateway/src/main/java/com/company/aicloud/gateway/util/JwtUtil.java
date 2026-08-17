package com.company.aicloud.gateway.util;

import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import javax.crypto.SecretKey;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Utility class for JWT operations.
 *
 * <p>
 * This class provides centralized JWT creation and validation
 * functionality for the API Gateway.
 *
 * <p>
 * Supported operations:
 *
 * <ul>
 *     <li>Create JWT access tokens</li>
 *     <li>Validate JWT signatures</li>
 *     <li>Validate token expiration</li>
 *     <li>Validate JWT issuer</li>
 *     <li>Extract subject</li>
 *     <li>Extract username</li>
 *     <li>Extract roles</li>
 *     <li>Extract Bearer token</li>
 * </ul>
 *
 * <p>
 * JJWT 0.12.x API is used.
 */
@Component
public class JwtUtil {

    /**
     * JWT signing key.
     */
    private final SecretKey signingKey;

    /**
     * JWT issuer.
     */
    private final String issuer;

    /**
     * JWT expiration period.
     */
    private final long expirationMs;

    /**
     * Create JwtUtil.
     *
     * @param secret JWT signing secret
     * @param issuer JWT issuer
     * @param expirationMs JWT expiration duration
     */
    public JwtUtil(
            @Value("${jwt.secret}") String secret,
            @Value(
                    "${jwt.issuer:http://localhost:8080}"
            )
            String issuer,
            @Value(
                    "${jwt.expiration-ms:3600000}"
            )
            long expirationMs) {

        if (secret == null
                || secret.isBlank()) {

            throw new IllegalArgumentException(
                    "JWT secret must not be empty"
            );
        }

        byte[] secretBytes =
                secret.getBytes(
                        StandardCharsets.UTF_8
                );

        if (secretBytes.length
                < Constants.MIN_JWT_SECRET_LENGTH) {

            throw new IllegalArgumentException(
                    "JWT secret must contain at least "
                    + Constants.MIN_JWT_SECRET_LENGTH
                    + " bytes"
            );
        }

        this.signingKey =
                Keys.hmacShaKeyFor(
                        secretBytes
                );

        this.issuer = issuer;

        if (expirationMs <= 0) {

            this.expirationMs =
                    Constants.DEFAULT_JWT_EXPIRATION_MS;

        } else {

            this.expirationMs =
                    expirationMs;
        }
    }

    // ============================================================
    // Token Creation
    // ============================================================

    /**
     * Generate a JWT token for a user.
     *
     * @param userId unique user ID
     * @param username username
     * @param roles user roles
     * @return signed JWT
     */
    public String generateToken(
            String userId,
            String username,
            Collection<String> roles) {

        Date issuedAt =
                new Date();

        Date expiration =
                new Date(
                        issuedAt.getTime()
                                + expirationMs
                );

        return Jwts.builder()

                .subject(userId)

                .issuer(issuer)

                .issuedAt(issuedAt)

                .expiration(expiration)

                .claim(
                        Constants.JWT_USER_ID,
                        userId
                )

                .claim(
                        Constants.JWT_USERNAME,
                        username
                )

                .claim(
                        Constants.JWT_ROLES,
                        roles != null
                                ? roles
                                : Collections.emptyList()
                )

                .signWith(signingKey)

                .compact();
    }

    /**
     * Generate a JWT with a single role.
     *
     * @param userId user ID
     * @param username username
     * @param role role
     * @return JWT token
     */
    public String generateToken(
            String userId,
            String username,
            String role) {

        List<String> roles =
                role == null
                        ? Collections.emptyList()
                        : List.of(role);

        return generateToken(
                userId,
                username,
                roles
        );
    }

    // ============================================================
    // Token Validation
    // ============================================================

    /**
     * Validate JWT.
     *
     * <p>
     * The following are checked:
     *
     * <ul>
     *     <li>Signature</li>
     *     <li>Expiration</li>
     *     <li>Issuer</li>
     *     <li>Token structure</li>
     * </ul>
     *
     * @param token JWT
     * @return true if valid
     */
    public boolean isTokenValid(
            String token) {

        if (token == null
                || token.isBlank()) {

            return false;
        }

        try {

            Claims claims =
                    parseToken(token);

            return claims.getSubject() != null;

        } catch (JwtException
                | IllegalArgumentException exception) {

            return false;
        }
    }

    /**
     * Validate token for a specific user.
     *
     * @param token JWT
     * @param userId expected user ID
     * @return true if valid
     */
    public boolean isTokenValid(
            String token,
            String userId) {

        if (!isTokenValid(token)) {

            return false;
        }

        String subject =
                extractSubject(token);

        return userId != null
                && userId.equals(subject);
    }

    /**
     * Parse and validate JWT.
     *
     * @param token JWT
     * @return JWT claims
     * @throws JwtException when token is invalid
     */
    public Claims parseToken(
            String token) {

        return Jwts.parser()

                .verifyWith(signingKey)

                .requireIssuer(issuer)

                .build()

                .parseSignedClaims(token)

                .getPayload();
    }

    // ============================================================
    // Claim Extraction
    // ============================================================

    /**
     * Extract subject from JWT.
     *
     * @param token JWT
     * @return subject
     */
    public String extractSubject(
            String token) {

        Claims claims =
                parseToken(token);

        return claims.getSubject();
    }

    /**
     * Extract user ID from JWT.
     *
     * @param token JWT
     * @return user ID
     */
    public String extractUserId(
            String token) {

        Claims claims =
                parseToken(token);

        String userId =
                claims.get(
                        Constants.JWT_USER_ID,
                        String.class
                );

        if (userId == null
                || userId.isBlank()) {

            userId =
                    claims.getSubject();
        }

        return userId;
    }

    /**
     * Extract username from JWT.
     *
     * @param token JWT
     * @return username
     */
    public String extractUsername(
            String token) {

        Claims claims =
                parseToken(token);

        String username =
                claims.get(
                        Constants.JWT_USERNAME,
                        String.class
                );

        if (username == null
                || username.isBlank()) {

            username =
                    claims.getSubject();
        }

        return username;
    }

    /**
     * Extract roles from JWT.
     *
     * @param token JWT
     * @return list of roles
     */
    public List<String> extractRoles(
            String token) {

        Claims claims =
                parseToken(token);

        Object roles =
                claims.get(
                        Constants.JWT_ROLES
                );

        if (roles instanceof Collection<?> collection) {

            return collection
                    .stream()
                    .map(Object::toString)
                    .toList();
        }

        if (roles instanceof String role
                && !role.isBlank()) {

            return List.of(role);
        }

        return Collections.emptyList();
    }

    /**
     * Extract issuer.
     *
     * @param token JWT
     * @return issuer
     */
    public String extractIssuer(
            String token) {

        return parseToken(token)
                .getIssuer();
    }

    /**
     * Extract expiration date.
     *
     * @param token JWT
     * @return expiration date
     */
    public Date extractExpiration(
            String token) {

        return parseToken(token)
                .getExpiration();
    }

    /**
     * Extract issued-at date.
     *
     * @param token JWT
     * @return issued-at date
     */
    public Date extractIssuedAt(
            String token) {

        return parseToken(token)
                .getIssuedAt();
    }

    // ============================================================
    // Expiration
    // ============================================================

    /**
     * Check whether a token is expired.
     *
     * @param token JWT
     * @return true if expired
     */
    public boolean isTokenExpired(
            String token) {

        try {

            Date expiration =
                    extractExpiration(token);

            return expiration.before(
                    new Date()
            );

        } catch (JwtException
                | IllegalArgumentException exception) {

            return true;
        }
    }

    /**
     * Get remaining token lifetime.
     *
     * @param token JWT
     * @return remaining milliseconds
     */
    public long getRemainingExpirationMs(
            String token) {

        try {

            Date expiration =
                    extractExpiration(token);

            long remaining =
                    expiration.getTime()
                            - System.currentTimeMillis();

            return Math.max(
                    remaining,
                    0
            );

        } catch (JwtException
                | IllegalArgumentException exception) {

            return 0;
        }
    }

    // ============================================================
    // Authorization Header
    // ============================================================

    /**
     * Extract JWT from an Authorization header.
     *
     * <pre>
     * Authorization: Bearer eyJhbGci...
     * </pre>
     *
     * @param authorizationHeader Authorization header
     * @return JWT token or null
     */
    public String extractBearerToken(
            String authorizationHeader) {

        if (authorizationHeader == null
                || authorizationHeader.isBlank()) {

            return null;
        }

        if (!authorizationHeader.startsWith(
                Constants.BEARER_PREFIX
        )) {

            return null;
        }

        String token =
                authorizationHeader.substring(
                        Constants.BEARER_PREFIX.length()
                ).trim();

        if (token.isBlank()) {

            return null;
        }

        return token;
    }

    /**
     * Validate an Authorization header.
     *
     * @param authorizationHeader Authorization header
     * @return true if a valid JWT exists
     */
    public boolean isAuthorizationHeaderValid(
            String authorizationHeader) {

        String token =
                extractBearerToken(
                        authorizationHeader
                );

        return token != null
                && isTokenValid(token);
    }

    // ============================================================
    // Configuration
    // ============================================================

    /**
     * Get JWT issuer.
     *
     * @return issuer
     */
    public String getIssuer() {

        return issuer;
    }

    /**
     * Get configured expiration period.
     *
     * @return expiration milliseconds
     */
    public long getExpirationMs() {

        return expirationMs;
    }
}