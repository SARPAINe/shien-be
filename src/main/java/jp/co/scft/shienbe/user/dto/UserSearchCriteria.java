package jp.co.scft.shienbe.user.dto;

import jp.co.scft.shienbe.common.exception.ValidationException;

/**
 * Immutable search criteria for user queries
 */
public record UserSearchCriteria(
        String status,
        String nativeLanguage,
        String emailPattern,
        int page,
        int size
) {
    public UserSearchCriteria {
        if (page < 0) {
            throw new ValidationException("Page cannot be negative");
        }
        if (size <= 0) {
            throw new ValidationException("Size must be positive");
        }
        if (size > 100) {
            throw new ValidationException("Size cannot exceed 100");
        }
    }

    /**
     * Create default search criteria
     */
    public static UserSearchCriteria defaultCriteria() {
        return new UserSearchCriteria(null, null, null, 0, 20);
    }

    /**
     * Create search criteria with only pagination
     */
    public static UserSearchCriteria withPagination(int page, int size) {
        return new UserSearchCriteria(null, null, null, page, size);
    }

    /**
     * Calculate offset for database queries
     */
    public int offset() {
        return page * size;
    }
}