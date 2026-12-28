package jp.co.scft.shienbe.room.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jp.co.scft.shienbe.room.model.RoomInfo;

import java.time.LocalDateTime;

public record RoomDto (
    Long roomId,
    String roomName,
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
    LocalDateTime createdAt,
    Long memberCount,
    LastMessageBodyDto lastMessageBody,
    Long unreadMessageCount,
    Boolean scrollToBottom,
    String avatarUrl  // presigned URL for room avatar
) {

    public record LastMessageBodyDto(
        String type,
        String originalText,
        String nativeText,
        Long senderId,
        String senderName,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
        LocalDateTime sentAt,
        Long imageCount
    ) {}

    public static RoomDto from(RoomInfo roomInfo) {
        LastMessageBodyDto lastMessageBody = buildLastMessageBody(roomInfo);
        boolean scrollToBottom = shouldScrollToBottom(roomInfo);
        
        return new RoomDto(
                roomInfo.getRoomId(),
                roomInfo.getRoomName(),
                roomInfo.getRoomCreatedAt(),
                roomInfo.getMemberCount(),
                lastMessageBody,
                roomInfo.getMessageCount() - roomInfo.getLastReadMessageRoomSeq(),
                scrollToBottom,
                roomInfo.getPresignedUrl()
        );
    }

    private static boolean shouldScrollToBottom(RoomInfo roomInfo) {
        if (roomInfo.getJoinedAt() == null || roomInfo.getFirstMessageAt() == null) {
            return false;
        }

        return roomInfo.getJoinedAt().isAfter(roomInfo.getFirstMessageAt())
                && roomInfo.getLastReadMessageRoomSeq() == 0;
    }

    private static LastMessageBodyDto buildLastMessageBody(RoomInfo roomInfo) {
        if (roomInfo.getLastMessageId() == null) {
            return null;
        }

        String messageType = roomInfo.getLastMessageImageCount() != null && roomInfo.getLastMessageImageCount() > 0
                ? "image"
                : "text";

        String senderName = roomInfo.getLastMessageSenderFirstName() + " " + roomInfo.getLastMessageSenderLastName();

        return new LastMessageBodyDto(
                messageType,
                roomInfo.getLastMessageOriginalText(),
                roomInfo.getLastMessageNativeText(),
                roomInfo.getLastMessageSenderId(),
                senderName,
                roomInfo.getLastMessageAt(),
                roomInfo.getLastMessageImageCount()
        );
    }
}
