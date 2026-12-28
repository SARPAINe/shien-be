package jp.co.scft.shienbe.reviewtext.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

public record ChatHistoryDto(
        Long messageSenderId,
        String messageSenderName,
        String roomName,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
        LocalDateTime messageCreatedAt,
        Long roomId,
        Long roomSeq,
        Long messageId,
        Long offset
) {
}
