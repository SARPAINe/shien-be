package jp.co.scft.shienbe.message.model;

import java.time.LocalDateTime;

/**
 * DTO for representing the last non-deleted message in a room.
 * Used for recomputing room metadata when messages are deleted.
 */
public class LastNonDeletedMessage {
    private Long messageId;
    private Long roomSeq;
    private LocalDateTime createdAt;

    public LastNonDeletedMessage() {
    }

    public LastNonDeletedMessage(Long messageId, Long roomSeq, LocalDateTime createdAt) {
        this.messageId = messageId;
        this.roomSeq = roomSeq;
        this.createdAt = createdAt;
    }

    public Long getMessageId() {
        return messageId;
    }

    public void setMessageId(Long messageId) {
        this.messageId = messageId;
    }

    public Long getRoomSeq() {
        return roomSeq;
    }

    public void setRoomSeq(Long roomSeq) {
        this.roomSeq = roomSeq;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "LastNonDeletedMessage{" +
                "messageId=" + messageId +
                ", roomSeq=" + roomSeq +
                ", createdAt=" + createdAt +
                '}';
    }
}

