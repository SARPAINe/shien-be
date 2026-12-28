package jp.co.scft.shienbe.room.dto;

import java.util.List;

public record RoomEventsResponse(
        Long roomId,
        Long minMessageId,
        Long maxMessageId,
        List<RoomEventDto> events
) {
    public static RoomEventsResponse from(Long roomId, Long minMessageId, Long maxMessageId, List<RoomEventDto> events) {
        return new RoomEventsResponse(roomId, minMessageId, maxMessageId, events);
    }
}
