package jp.co.scft.shienbe.user.dto;

import jp.co.scft.shienbe.common.exception.ValidationException;

/**
 * DTO for updating user status
 */
public record UpdateStatusRequestDto(
        String status
) {
    public UpdateStatusRequestDto {
        if (status == null || status.trim().isEmpty()) {
            throw new ValidationException("Status cannot be empty");
        }
        if (!status.equals("active") && !status.equals("inactive")) {
            throw new ValidationException("Status must be either 'active' or 'inactive'");
        }
    }
}