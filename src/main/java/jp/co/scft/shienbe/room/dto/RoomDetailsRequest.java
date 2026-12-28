package jp.co.scft.shienbe.room.dto;

import jp.co.scft.shienbe.common.exception.ValidationException;

public record RoomDetailsRequest(
    Long roomId
) {
    public RoomDetailsRequest {
        if (roomId == null) {
            throw new ValidationException("roomId must not be null");
        }
    }
}
