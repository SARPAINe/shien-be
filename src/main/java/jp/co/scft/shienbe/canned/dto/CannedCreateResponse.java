package jp.co.scft.shienbe.canned.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jp.co.scft.shienbe.canned.model.MyTempCannedMessage;

import java.time.LocalDateTime;

public record CannedCreateResponse(
        Long cannedId,
        Long userId,
        String japaneseText,
        String nativeText,
        String groupType,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
        LocalDateTime createdAt,
        Integer position
) {
    public static CannedCreateResponse from(MyTempCannedMessage message) {
        return new CannedCreateResponse(
                message.getCannedId(),
                message.getUserId(),
                message.getJapaneseText(),
                message.getNativeText(),
                message.getGroupType(),
                message.getCreatedAt(),
                message.getPosition()
        );
    }
}
