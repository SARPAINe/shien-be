package jp.co.scft.shienbe.room.dto;

import jp.co.scft.shienbe.room.model.RoomEvent;

import java.time.LocalDateTime;

public record RoomEventDto(
        Long eventId,
        Long roomId,
        Long afterMessageId,
        String eventText,
        LocalDateTime createdAt
) {
    public static RoomEventDto from(RoomEvent roomEvent) {
        return new RoomEventDto(
                roomEvent.getEventId(),
                roomEvent.getRoomId(),
                roomEvent.getAfterMessageId(),
                roomEvent.getEventText(),
                roomEvent.getCreatedAt()
        );
    }
}

