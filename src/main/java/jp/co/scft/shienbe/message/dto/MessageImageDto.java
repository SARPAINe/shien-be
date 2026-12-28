package jp.co.scft.shienbe.message.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

public record MessageImageDto(
        Long imageId,
        Long messageId,
        String imageKey,
        String originalName,
        Integer orderNo,
        String presignedUrl,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
        LocalDateTime presignedUrlExpiresAt
) {
}

