package jp.co.scft.shienbe.message.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jp.co.scft.shienbe.message.model.RoomReadOffset;

import java.time.LocalDateTime;

public record MessageMarkReadResponse(
        Long userId,
        Long roomId,
        Long lastReadMessageRoomSeq,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
        LocalDateTime lastReadAt
) {

    public static MessageMarkReadResponse from(RoomReadOffset roomReadOffset) {
        return new MessageMarkReadResponse(
                roomReadOffset.getUserId(),
                roomReadOffset.getRoomId(),
                roomReadOffset.getLastReadMessageRoomSeq(),
                roomReadOffset.getLastReadAt()
        );
    }
}
