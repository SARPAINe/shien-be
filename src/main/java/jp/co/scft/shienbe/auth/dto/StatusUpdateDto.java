package jp.co.scft.shienbe.auth.dto;

import jp.co.scft.shienbe.common.exception.ValidationException;

/**
 * DTO for user status update operations
 */
public record StatusUpdateDto(
    String status,
    String reason
) {
    public StatusUpdateDto {
        if (status == null || status.trim().isEmpty()) {
            throw new ValidationException("Status cannot be empty");
        }
        if (!isValidStatus(status)) {
            throw new ValidationException("Status must be 'active', 'inactive', or 'pending'");
        }
    }

    /**
     * Validate user status
     */
    private static boolean isValidStatus(String status) {
        return "active".equals(status) || "inactive".equals(status) || "pending".equals(status);
    }

    /**
     * Factory method for activating user
     */
    public static StatusUpdateDto activate(String reason) {
        return new StatusUpdateDto("active", reason);
    }

    /**
     * Factory method for deactivating user
     */
    public static StatusUpdateDto deactivate(String reason) {
        return new StatusUpdateDto("inactive", reason);
    }

    /**
     * Factory method for setting user as pending
     */
    public static StatusUpdateDto pending(String reason) {
        return new StatusUpdateDto("pending", reason);
    }

    /**
     * Check if status is active
     */
    public boolean isActive() {
        return "active".equals(status);
    }

    /**
     * Check if reason is provided
     */
    public boolean hasReason() {
        return reason != null && !reason.trim().isEmpty();
    }
}