package jp.co.scft.shienbe.websocket;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth0.jwt.interfaces.JWTVerifier;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jp.co.scft.shienbe.user.repository.UserRepositoryInterface;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

import java.util.Optional;

/**
 * Service for validating JWT tokens in WebSocket connections
 */
@ApplicationScoped
public class WebSocketJwtValidator {

    @ConfigProperty(name = "jp.co.scft.shienbe.jwt.secret")
    String secret;

    @Inject
    Logger logger;

    @Inject
    UserRepositoryInterface userRepository;

    /**
     * Validate JWT token, extract user ID and session ID, and verify against database
     * @param token JWT token string
     * @return Optional containing WebSocketAuthInfo if valid, empty if invalid
     */
    public Optional<WebSocketAuthInfo> validateAndExtractAuthInfo(String token) {
        if (token == null || token.trim().isEmpty()) {
            logger.warn("Token is null or empty");
            return Optional.empty();
        }

        try {
            Algorithm algorithm = Algorithm.HMAC256(secret);
            JWTVerifier verifier = JWT.require(algorithm).build();
            DecodedJWT jwt = verifier.verify(token);

            Long userId = jwt.getClaim("user_id").asLong();
            String sessionId = jwt.getClaim("sessionId").asString();

            if (userId == null) {
                logger.warn("Token does not contain user_id claim");
                return Optional.empty();
            }

            if (sessionId == null || sessionId.trim().isEmpty()) {
                logger.warn("Token does not contain sessionId claim");
                return Optional.empty();
            }

            // Verify session ID against database
            String storedSessionId = userRepository.getSessionId(userId);
            if (storedSessionId == null || !storedSessionId.equals(sessionId)) {
                logger.warnf("Session ID mismatch for user %d. Token: %s, DB: %s",
                    userId, sessionId, storedSessionId);
                return Optional.empty();
            }

            logger.infof("Token and session validated successfully for user: %d, session: %s", userId, sessionId);
            return Optional.of(new WebSocketAuthInfo(userId, sessionId));

        } catch (Exception e) {
            logger.errorf(e, "Token validation failed: %s", e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Legacy method for backward compatibility
     * @deprecated Use validateAndExtractAuthInfo instead
     */
    @Deprecated
    public Optional<Long> validateAndExtractUserId(String token) {
        return validateAndExtractAuthInfo(token).map(WebSocketAuthInfo::userId);
    }

    /**
     * Record to hold WebSocket authentication information
     */
    public record WebSocketAuthInfo(Long userId, String sessionId) {}
}

