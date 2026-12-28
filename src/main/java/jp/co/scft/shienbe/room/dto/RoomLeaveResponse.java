package jp.co.scft.shienbe.room.dto;

public record RoomLeaveResponse(
        Long roomId,
        Long userId
) {
    public static RoomLeaveResponse from(Long roomId, Long userId) {
        return new RoomLeaveResponse(roomId, userId);
    }
}
