package jp.co.scft.shienbe.auth.dto;

import jp.co.scft.shienbe.common.exception.ValidationException;
import jp.co.scft.shienbe.user.dto.UserDto;

/**
 * Response DTO for successful login operations
 */
public record UserLoginResponseDto(
    String accessToken,
    String refreshToken,
    long expiresIn,
    UserDto user
) {
    public UserLoginResponseDto {
        if (accessToken == null || accessToken.trim().isEmpty()) {
            throw new ValidationException("Access token cannot be empty");
        }
        if (refreshToken == null || refreshToken.trim().isEmpty()) {
            throw new ValidationException("Refresh token cannot be empty");
        }
        if (expiresIn <= 0) {
            throw new ValidationException("Expires in must be positive");
        }
        if (user == null) {
            throw new ValidationException("User data cannot be null");
        }
    }

    /**
     * Factory method to create login response
     */
    public static UserLoginResponseDto create(String accessToken, String refreshToken, 
                                            long expiresIn, UserDto user) {
        return new UserLoginResponseDto(accessToken, refreshToken, expiresIn, user);
    }

    /**
     * Check if token is near expiry (within 5 minutes)
     */
    public boolean isNearExpiry() {
        return expiresIn <= 300; // 5 minutes in seconds
    }
}