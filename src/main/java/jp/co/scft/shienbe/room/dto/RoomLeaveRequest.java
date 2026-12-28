package jp.co.scft.shienbe.room.dto;

import jp.co.scft.shienbe.common.exception.ValidationException;

public record RoomLeaveRequest(
        Long roomId
) {

    public RoomLeaveRequest {
        if (roomId == null) {
            throw new ValidationException("Room id cannot be null");
        }
    }
}
