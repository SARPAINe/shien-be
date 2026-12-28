package jp.co.scft.shienbe.auth.service;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import jp.co.scft.shienbe.common.exception.ValidationException;
import jp.co.scft.shienbe.common.validation.UserValidator;
import jp.co.scft.shienbe.user.User;
import jp.co.scft.shienbe.user.UserToken;
import jp.co.scft.shienbe.user.UserTokenMapper;
import jp.co.scft.shienbe.user.repository.UserRepositoryInterface;
import jp.co.scft.shienbe.user.dto.LoginRequestDto;
import jp.co.scft.shienbe.user.dto.LoginResponseDto;
import jp.co.scft.shienbe.common.exception.AuthenticationException;
import jp.co.scft.shienbe.common.exception.ResourceNotFoundException;
import io.quarkus.elytron.security.common.BcryptUtil;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.List;
import java.util.UUID;

/**
 * Implementation of AuthService for handling authentication operations.
 */
@ApplicationScoped
@Transactional
public class AuthService implements AuthServiceInterface {

    @Inject
    UserRepositoryInterface userRepository;

    @Inject
    UserTokenMapper userTokenMapper;

    @Inject
    UserValidator userValidator;

    @ConfigProperty(name = "jp.co.scft.shienbe.jwt.secret")
    String secret;

    @ConfigProperty(name = "jp.co.scft.shienbe.jwt.access-expires", defaultValue = "3600")
    long accessExpires;

    @ConfigProperty(name = "jp.co.scft.shienbe.jwt.refresh-expires", defaultValue = "1209600")
    long refreshExpires;

    @Override
    public LoginResponseDto login(LoginRequestDto loginRequest) {
        // Find user by email
        User user = userRepository.findByEmail(loginRequest.email())
                .orElseThrow(() -> new AuthenticationException("Invalid email or password"));

        // Check if user is active
        if (!"active".equals(user.getStatus())) {
            throw new AuthenticationException("User account is inactive");
        }

        // In production, verify password hash
        if (!verifyPassword(loginRequest.password(), user.getPasswordHash())) {
            throw new AuthenticationException("Invalid email or password");
        }

        // Generate new session ID
        String sessionId = UUID.randomUUID().toString();

        // Update user's session ID in database
        userRepository.updateSessionId(user.getUserId(), sessionId);

        // Generate tokens with session ID
        String accessToken = generateAccessToken(user, sessionId);
        String refreshToken = generateRefreshToken(user);

        // Save refresh token to database
        UserToken userToken = new UserToken();
        userToken.setUserId(user.getUserId());
        userToken.setRefreshToken(refreshToken);
        Instant now = Instant.now();
        userToken.setIssuedAt(LocalDateTime.ofInstant(now, ZoneOffset.UTC));
        userToken.setExpiresAt(LocalDateTime.ofInstant(now.plusSeconds(refreshExpires), ZoneOffset.UTC));
        userToken.setIsRevoked(false);

        userTokenMapper.insert(userToken);

        return new LoginResponseDto(
                user.getUserId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getStatus(),
                user.getNativeLanguage(),
                accessToken,
                refreshToken,
                userToken.getExpiresAt());
    }

    @Override
    public void logout(String refreshToken) {
        if (refreshToken == null || refreshToken.trim().isEmpty()) {
            throw new ValidationException("Refresh token cannot be empty");
        }
        boolean isValid = isValidRefreshToken(refreshToken);
        if (!isValid) {
            throw new AuthenticationException("Invalid refresh token");
        }

        userTokenMapper.revokeByRefreshToken(refreshToken);
    }

    @Override
    public void logoutFromAllDevices(Long userId) {
        userValidator.validateUsersExist(List.of(userId));

        userTokenMapper.revokeAllTokensByUserId(userId);
    }

    @Override
    public LoginResponseDto refreshToken(String refreshToken) {
        if (refreshToken == null || refreshToken.trim().isEmpty()) {
            throw new ValidationException("Refresh token cannot be empty");
        }

        UserToken userToken = userTokenMapper.findByRefreshToken(refreshToken);
        if (userToken == null || !userToken.isValid()) {
            throw new AuthenticationException("Invalid or expired refresh token");
        }

        // Get user
        User user = userRepository.findById(userToken.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Check if user is still active
        if (!"active".equals(user.getStatus())) {
            throw new AuthenticationException("User account is inactive");
        }

        // Delete the old refresh token
        userTokenMapper.deleteByRefreshToken(refreshToken);

        // Generate new session ID
        String sessionId = UUID.randomUUID().toString();

        // Update user's session ID in database
        userRepository.updateSessionId(user.getUserId(), sessionId);

        // Generate new tokens with session ID
        String newAccessToken = generateAccessToken(user, sessionId);
        String newRefreshToken = generateRefreshToken(user);

        // Save new refresh token to database
        UserToken newUserToken = new UserToken();
        newUserToken.setUserId(user.getUserId());
        newUserToken.setRefreshToken(newRefreshToken);
        Instant now = Instant.now();
        newUserToken.setIssuedAt(LocalDateTime.ofInstant(now, ZoneOffset.UTC));
        newUserToken.setExpiresAt(LocalDateTime.ofInstant(now.plusSeconds(refreshExpires), ZoneOffset.UTC));
        newUserToken.setIsRevoked(false);

        userTokenMapper.insert(newUserToken);

        return new LoginResponseDto(
                user.getUserId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getStatus(),
                user.getNativeLanguage(),
                newAccessToken,
                newRefreshToken,
                newUserToken.getExpiresAt());
    }

    @Override
    public boolean isValidRefreshToken(String refreshToken) {
        if (refreshToken == null || refreshToken.trim().isEmpty()) {
            return false;
        }

        UserToken userToken = userTokenMapper.findByRefreshToken(refreshToken);
        return userToken != null && userToken.isValid();
    }

    /**
     * Generate JWT access token (simplified for demo)
     * In production, use proper JWT library like Smallrye JWT
     */
    private String generateAccessToken(User user, String sessionId) {
        Instant now = Instant.now();
        return JWT.create()
                .withIssuedAt(Date.from(now))
                .withExpiresAt(Date.from(now.plusSeconds(accessExpires)))
                .withClaim("user_id", user.getUserId())
                .withClaim("sessionId", sessionId)
                .sign(alg());
    }

    /**
     * Generate random refresh token
     */
    private String generateRefreshToken(User user) {
        Instant now = Instant.now();
        return JWT.create()
                .withIssuedAt(Date.from(now))
                .withExpiresAt(Date.from(now.plusSeconds(refreshExpires)))
                .withClaim("user_id", user.getUserId())
                .withClaim("type", "refresh")
                .sign(alg());
    }

    /**
     * Verify password against hash using BCrypt
     */
    private boolean verifyPassword(String password, String passwordHash) {
        return BcryptUtil.matches(password, passwordHash);
    }

    private Algorithm alg() {
        return Algorithm.HMAC256(secret);
    }

}