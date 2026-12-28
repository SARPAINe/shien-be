package jp.co.scft.shienbe.reviewtext.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

public record ReviewStatsResponse(
        Long totalReviews,
        Long memorizedCount,
        Long unmemorizedCount,
        Long memorizedPercentage,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
        LocalDateTime latestReviewDate
) {
}
