package jp.co.scft.shienbe.reviewtext.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public record ReviewTextListResponse(
        Long reviewId,
        String status,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
        LocalDateTime updatedAt,
        String reviewText,
        ChatHistoryDto chatHistory
) {
    public static ReviewTextListResponse of(Long reviewId, String status, LocalDateTime updatedAt, 
                                           String reviewText, ChatHistoryDto chatHistory) {
            
        return new ReviewTextListResponse(
                reviewId,
                status,
                updatedAt,
                reviewText,
                chatHistory
        );
    }
}
