package jp.co.scft.shienbe.reviewtext.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jp.co.scft.shienbe.reviewtext.model.ReviewText;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public record ReviewTextRegisterResponse(
        Long reviewId,
        Long userId,
        Long messageId,
        String status,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
        LocalDateTime timestamp
) {
    public static ReviewTextRegisterResponse from(ReviewText reviewText) {
            
        return new ReviewTextRegisterResponse(
                reviewText.getReviewId(),
                reviewText.getUserId(),
                reviewText.getMessageId(),
                reviewText.getStatus(),
                reviewText.getRegisteredAt()
        );
    }
}
