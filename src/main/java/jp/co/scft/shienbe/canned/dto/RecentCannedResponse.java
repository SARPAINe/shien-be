package jp.co.scft.shienbe.canned.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

public record RecentCannedResponse(
        Long id,
        Long cannedId,
        String japaneseText,
        String nativeText,
        String groupType,
        Boolean isSystem,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
        LocalDateTime usedAt
) {
}
