package jp.co.scft.shienbe.message.model;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

public class RoomReadOffset {
    private Long userId;
    private Long roomId;
    private Long lastReadMessageRoomSeq;
    private LocalDateTime lastReadAt;

    public RoomReadOffset() {

    }
    public RoomReadOffset(Long roomId, Long userId, Long lastReadMessageRoomSeq) {
        this.roomId = roomId;
        this.userId = userId;
        this.lastReadMessageRoomSeq = lastReadMessageRoomSeq;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getRoomId() {
        return roomId;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
    }

    public Long getLastReadMessageRoomSeq() {
        return lastReadMessageRoomSeq;
    }

    public void setLastReadMessageRoomSeq(Long lastReadMessageRoomSeq) {
        this.lastReadMessageRoomSeq = lastReadMessageRoomSeq;
    }

    public LocalDateTime getLastReadAt() {
        return lastReadAt;
    }

    public void setLastReadAt(LocalDateTime lastReadAt) {
        this.lastReadAt = lastReadAt;
    }
}
