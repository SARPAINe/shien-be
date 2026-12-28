package jp.co.scft.shienbe.reviewtext.dto;

import jp.co.scft.shienbe.common.exception.ValidationException;

public record ReviewTextRegisterRequest(
        Long messageId,
        String reviewText
) {
    public ReviewTextRegisterRequest {
        if (messageId == null) {
            throw new ValidationException("Message ID cannot be null");
        }
        if (messageId <= 0) {
            throw new ValidationException("Message ID must be a positive number");
        }
        if (reviewText == null || reviewText.trim().isEmpty()) {
            throw new ValidationException("Review text cannot be empty");
        }
    }
}
