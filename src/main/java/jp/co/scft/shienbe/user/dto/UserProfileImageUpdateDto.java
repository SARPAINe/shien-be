package jp.co.scft.shienbe.user.dto;

import jp.co.scft.shienbe.common.exception.ValidationException;

/**
 * Request DTO for updating user profile image
 */
public record UserProfileImageUpdateDto(
        String imageKey
) {
    public UserProfileImageUpdateDto {
        if (imageKey == null || imageKey.trim().isEmpty()) {
            throw new ValidationException("Image key cannot be empty");
        }
    }
}
