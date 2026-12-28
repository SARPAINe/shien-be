package jp.co.scft.shienbe.auth.dto;

import jp.co.scft.shienbe.common.exception.ValidationException;

/**
 * DTO for refresh token requests
 */
public record RefreshTokenRequestDto(
        String refreshToken
) {
    public RefreshTokenRequestDto {
        if (refreshToken == null || refreshToken.trim().isEmpty()) {
            throw new ValidationException("Refresh token cannot be empty");
        }
    }
}