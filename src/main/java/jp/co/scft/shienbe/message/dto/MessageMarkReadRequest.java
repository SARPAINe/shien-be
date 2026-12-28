package jp.co.scft.shienbe.message.dto;

import jp.co.scft.shienbe.common.exception.ValidationException;
import jp.co.scft.shienbe.message.model.RoomReadOffset;

public record MessageMarkReadRequest(
        Long roomId,
        Long lastReadMessageRoomSeq
) {

    public MessageMarkReadRequest {
        if (roomId == null || roomId <= 0) {
            throw new ValidationException("Invalid roomId");
        }

        if (lastReadMessageRoomSeq == null || lastReadMessageRoomSeq <= 0) {
            throw new ValidationException("Invalid lastReadMessageRoomSeq");
        }
    }

    public static RoomReadOffset toEntity(MessageMarkReadRequest messageMarkReadRequest, Long userId) {
        return new RoomReadOffset(
                messageMarkReadRequest.roomId(),
                userId,
                messageMarkReadRequest.lastReadMessageRoomSeq()
        );
    }
}
