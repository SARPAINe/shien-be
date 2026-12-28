package jp.co.scft.shienbe.message.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jp.co.scft.shienbe.message.model.Message;
import jp.co.scft.shienbe.message.model.MessageInfo;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

public record MessageDto(
        Long messageId,
        Long roomId,
        Long roomSeq,
        Long senderUserId,
        String firstName,
        String lastName,
        String avatarUrl,
        Integer messageSeen,
        String senderLanguage,
        MessageBodyDto body,
        String metadata,
        Integer isDeleted,
        String deletedText,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
        LocalDateTime createdAt,
        List<String> images
) {
    public MessageDto {
        // Default images to empty array if null
        if (images == null) {
            images = Collections.emptyList();
        }
    }

    public static MessageDto fromMessageInfo(MessageInfo messageInfo) {
        MessageBodyDto body = new MessageBodyDto(
                messageInfo.getJapaneseText(),
                messageInfo.getVietnameseText(),
                messageInfo.getIndonesianText(),
                messageInfo.getTagalogText()
        );

        return new MessageDto(
                messageInfo.getMessageId(),
                messageInfo.getRoomId(),
                messageInfo.getRoomSeq(),
                messageInfo.getSenderUserId(),
                messageInfo.getFirstName(),
                messageInfo.getLastName(),
                messageInfo.getAvatarUrl(),
                messageInfo.getMessageSeen(),
                messageInfo.getSenderLanguage(),
                body,
                messageInfo.getMetadata(),
                messageInfo.getIsDeleted(),
                messageInfo.getDeletedText(),
                messageInfo.getCreatedAt(),
                Collections.emptyList() // images
        );
    }
}

