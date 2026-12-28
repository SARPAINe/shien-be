package jp.co.scft.shienbe.canned.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jp.co.scft.shienbe.canned.model.MyTempCannedMessage;
import jp.co.scft.shienbe.canned.model.SystemCannedMessage;

import java.time.LocalDateTime;

public record CannedMessageDto(
        Long cannedId,
        Long userId,
        String japaneseText,
        String nativeText,
        String groupType,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
        LocalDateTime createdAt,
        Integer position,
        Boolean isSystem
) {
    public static CannedMessageDto fromMyTemp(MyTempCannedMessage message) {
        return new CannedMessageDto(
                message.getCannedId(),
                message.getUserId(),
                message.getJapaneseText(),
                message.getNativeText(),
                message.getGroupType(),
                message.getCreatedAt(),
                message.getPosition(),
                false
        );
    }

    public static CannedMessageDto fromSystem(SystemCannedMessage message, String nativeTextForUser) {
        return new CannedMessageDto(
                message.getCannedId(),
                null, // System messages don't have userId
                message.getJapaneseText(),
                nativeTextForUser, // Selected based on user's native language
                message.getGroupType(),
                null, // System messages don't have createdAt
                null, // System messages don't have position
                true
        );
    }
}
