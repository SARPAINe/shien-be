package jp.co.scft.shienbe.room.dto;

public record RoomUpdateRequest(
        String roomName,
        String metadata
) {
}
