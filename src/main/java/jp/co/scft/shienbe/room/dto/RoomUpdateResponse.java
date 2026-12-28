package jp.co.scft.shienbe.room.dto;

import jp.co.scft.shienbe.room.model.Room;

public record RoomUpdateResponse(
        Long room_id,
        String room_name,
        String metadata
) {
    public static RoomUpdateResponse from(Room room) {
        return new RoomUpdateResponse(
                room.getRoomId(),
                room.getRoomName(),
                room.getMetadata()
        );
    }
}
