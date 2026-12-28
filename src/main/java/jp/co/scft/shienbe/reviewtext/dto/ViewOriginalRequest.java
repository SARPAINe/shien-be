package jp.co.scft.shienbe.reviewtext.dto;

import jp.co.scft.shienbe.common.exception.ValidationException;

public record ViewOriginalRequest(
        Long reviewId
) {
    public ViewOriginalRequest {
        if (reviewId == null) {
            throw new ValidationException("Review ID cannot be null");
        }
        if (reviewId <= 0) {
            throw new ValidationException("Review ID must be a positive number");
        }
    }
}
