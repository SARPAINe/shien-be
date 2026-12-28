package jp.co.scft.shienbe.room.model;

import jp.co.scft.shienbe.room.constants.RoomEventType;

import java.time.LocalDateTime;

public class RoomEvent {
    private Long eventId;
    private Long roomId;
    private Long afterMessageId;
    private RoomEventType eventType;
    private String eventText;
    private LocalDateTime createdAt;

    public RoomEvent() {
    }

    public RoomEvent(Long roomId, Long afterMessageId, RoomEventType eventType, String eventText) {
        this.roomId = roomId;
        this.afterMessageId = afterMessageId;
        this.eventType = eventType;
        this.eventText = eventText;
    }

    // Getters and Setters
    public Long getEventId() {
        return eventId;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public Long getRoomId() {
        return roomId;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
    }

    public Long getAfterMessageId() {
        return afterMessageId;
    }

    public void setAfterMessageId(Long afterMessageId) {
        this.afterMessageId = afterMessageId;
    }

    public RoomEventType getEventType() {
        return eventType;
    }

    public void setEventType(RoomEventType eventType) {
        this.eventType = eventType;
    }

    public String getEventText() {
        return eventText;
    }

    public void setEventText(String eventText) {
        this.eventText = eventText;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

