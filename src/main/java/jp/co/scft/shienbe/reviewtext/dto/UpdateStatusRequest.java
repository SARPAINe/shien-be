package jp.co.scft.shienbe.reviewtext.dto;

import jp.co.scft.shienbe.common.exception.ValidationException;

public record UpdateStatusRequest(
        Long reviewId,
        String status
) {
    public UpdateStatusRequest {
        if (reviewId == null) {
            throw new ValidationException("Review ID cannot be null");
        }
        if (reviewId <= 0) {
            throw new ValidationException("Review ID must be a positive number");
        }
        if (status == null || status.trim().isEmpty()) {
            throw new ValidationException("Status cannot be empty");
        }
        // Validate status enum value
        if (!status.equals("memorized") && !status.equals("unmemorized")) {
            throw new ValidationException("Status must be either 'memorized' or 'unmemorized'");
        }
    }
}
