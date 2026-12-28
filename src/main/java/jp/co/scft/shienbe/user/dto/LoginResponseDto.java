package jp.co.scft.shienbe.user.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

/**
 * DTO for login responses containing user info and tokens
 */
public record LoginResponseDto(
                Long userId,
                String firstName,
                String lastName,
                String email,
                String status,
                String nativeLanguage,
                String accessToken,
                String refreshToken,
                @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
                LocalDateTime tokenExpiresAt) {
}