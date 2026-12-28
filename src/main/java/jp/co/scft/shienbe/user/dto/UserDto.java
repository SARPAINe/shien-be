package jp.co.scft.shienbe.user.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jp.co.scft.shienbe.common.exception.ValidationException;
import jp.co.scft.shienbe.user.User;
import java.time.LocalDateTime;

/**
 * DTO for User responses (excluding sensitive data like password)
 */
public record UserDto(
        Long userId,
        String firstName,
        String lastName,
        String romanizedName,
        String email,
        boolean active,
        String nativeLanguage,
        String avatarUrl,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
        LocalDateTime presignedUrlExpiresAt,
        LocalDateTime createdAt,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
        LocalDateTime updatedAt
) {
    public UserDto {
        if (userId == null) {
            throw new ValidationException("User ID cannot be null");
        }
        if (firstName == null || firstName.trim().isEmpty()) {
            throw new ValidationException("First name cannot be empty");
        }
        if (lastName == null || lastName.trim().isEmpty()) {
            throw new ValidationException("Last name cannot be empty");
        }
        if (email == null || email.trim().isEmpty()) {
            throw new ValidationException("Email cannot be empty");
        }
    }

    // Create DTO from Entity
    public static UserDto from(User user) {
        return new UserDto(
                user.getUserId(),
                user.getFirstName(),
                user.getLastName(),
                user.getRomanizedName(),
                user.getEmail(),
                "active".equals(user.getStatus()),
                user.getNativeLanguage(),
                user.getAvatarUrl(),
                user.getPresignedUrlExpiresAt(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }

    // Convenience method for full name
    public String getFullName() {
        return firstName + " " + lastName;
    }

    // Check if user has avatar
    public boolean hasAvatar() {
        return avatarUrl != null && !avatarUrl.trim().isEmpty();
    }
}