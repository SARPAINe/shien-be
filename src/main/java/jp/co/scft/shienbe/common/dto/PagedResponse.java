package jp.co.scft.shienbe.common.dto;

import jp.co.scft.shienbe.common.exception.ValidationException;

/**
 * Generic paginated response wrapper
 */
public record PagedResponse<T>(
        java.util.List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {
    public PagedResponse {
        if (content == null) {
            content = java.util.List.of();
        }
        if (page < 0) {
            throw new ValidationException("Page cannot be negative");
        }
        if (size <= 0) {
            throw new ValidationException("Size must be positive");
        }
        if (totalElements < 0) {
            throw new ValidationException("Total elements cannot be negative");
        }
    }

    /**
     * Create a paged response from content and pagination info
     */
    public static <T> PagedResponse<T> of(java.util.List<T> content, int page, int size, long totalElements) {
        int totalPages = (int) Math.ceil((double) totalElements / size);
        boolean isFirst = page == 0;
        boolean isLast = page >= totalPages - 1 || totalElements == 0;
        
        return new PagedResponse<>(content, page, size, totalElements, totalPages, isFirst, isLast);
    }

    /**
     * Create an empty paged response
     */
    public static <T> PagedResponse<T> empty(int page, int size) {
        return new PagedResponse<>(java.util.List.of(), page, size, 0, 0, true, true);
    }

    /**
     * Check if this page has next page
     */
    public boolean hasNext() {
        return !last;
    }

    /**
     * Check if this page has previous page
     */
    public boolean hasPrevious() {
        return !first;
    }
}