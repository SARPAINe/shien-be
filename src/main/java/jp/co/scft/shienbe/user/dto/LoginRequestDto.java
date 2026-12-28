package jp.co.scft.shienbe.user.dto;

import jp.co.scft.shienbe.common.exception.ValidationException;

/**
 * DTO for login requests
 */
public record LoginRequestDto(
        String email,
        String password) {
    public LoginRequestDto {
        if (email == null || email.trim().isEmpty()) {
            throw new ValidationException("Email cannot be empty");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new ValidationException("Password cannot be empty");
        }
    }
}