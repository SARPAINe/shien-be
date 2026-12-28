package jp.co.scft.shienbe.room.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jp.co.scft.shienbe.room.model.Room;

import java.time.LocalDateTime;

public record RoomCreateResponse(
        Long roomId,
        String roomName,
        Long memberCount,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'")
        LocalDateTime createdAt,
        String avatarUrl  // presigned URL for room avatar
) {
    public static RoomCreateResponse from(Room room) {
        return new RoomCreateResponse(
                room.getRoomId(),
                room.getRoomName(),
                room.getMemberCount(),
                room.getCreatedAt(),
                room.getPresignedUrl()
        );
    }
}
