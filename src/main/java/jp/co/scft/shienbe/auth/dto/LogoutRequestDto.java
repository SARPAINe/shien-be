package jp.co.scft.shienbe.auth.dto;

import jp.co.scft.shienbe.common.exception.ValidationException;

/**
 * DTO for logout requests containing refresh token
 */
public record LogoutRequestDto(
        String refreshToken
) {
    public LogoutRequestDto {
        if (refreshToken == null || refreshToken.trim().isEmpty()) {
            throw new ValidationException("Refresh token cannot be empty");
        }
    }
}