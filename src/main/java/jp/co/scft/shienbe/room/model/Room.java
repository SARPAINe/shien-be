package jp.co.scft.shienbe.room.model;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

public class Room {
    private Long roomId;
    private String roomName;
    private LocalDateTime createdAt;
    private Long lastMessageId;
    private LocalDateTime lastMessageAt;
    private Long lastRoomSeq;
    private Long messageCount;
    private Long memberCount;
    private String metadata;    // TODO: Need to change this to json
    private String imageKey;
    private String presignedUrl;
    private LocalDateTime presignedUrlExpiresAt;

    public Room() {
    }

    public Room(Long roomId, String roomName, LocalDateTime createdAt, Long lastMessageId, LocalDateTime lastMessageAt,
                Long lastRoomSeq, Long messageCount, Long memberCount, String metadata, String imageKey,
                String presignedUrl, LocalDateTime presignedUrlExpiresAt) {
        this.roomId = roomId;
        this.roomName = roomName;
        this.createdAt = createdAt;
        this.lastMessageId = lastMessageId;
        this.lastMessageAt = lastMessageAt;
        this.lastRoomSeq = lastRoomSeq;
        this.messageCount = messageCount;
        this.memberCount = memberCount;
        this.metadata = metadata;
        this.imageKey = imageKey;
        this.presignedUrl = presignedUrl;
        this.presignedUrlExpiresAt = presignedUrlExpiresAt;
    }

    public Long getRoomId() {
        return roomId;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
    }

    public String getRoomName() {
        return roomName;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Long getLastMessageId() {
        return lastMessageId;
    }

    public void setLastMessageId(Long lastMessageId) {
        this.lastMessageId = lastMessageId;
    }

    public LocalDateTime getLastMessageAt() {
        return lastMessageAt;
    }

    public void setLastMessageAt(LocalDateTime lastMessageAt) {
        this.lastMessageAt = lastMessageAt;
    }

    public Long getLastRoomSeq() {
        return lastRoomSeq;
    }

    public void setLastRoomSeq(Long lastRoomSeq) {
        this.lastRoomSeq = lastRoomSeq;
    }

    public Long getMessageCount() {
        return messageCount;
    }

    public void setMessageCount(Long messageCount) {
        this.messageCount = messageCount;
    }

    public Long getMemberCount() {
        return memberCount;
    }

    public void setMemberCount(Long memberCount) {
        this.memberCount = memberCount;
    }

    public String getMetadata() {
        return metadata;
    }

    public void setMetadata(String metadata) {
        this.metadata = metadata;
    }

    public String getImageKey() {
        return imageKey;
    }

    public void setImageKey(String imageKey) {
        this.imageKey = imageKey;
    }

    public String getPresignedUrl() {
        return presignedUrl;
    }

    public void setPresignedUrl(String presignedUrl) {
        this.presignedUrl = presignedUrl;
    }

    public LocalDateTime getPresignedUrlExpiresAt() {
        return presignedUrlExpiresAt;
    }

    public void setPresignedUrlExpiresAt(LocalDateTime presignedUrlExpiresAt) {
        this.presignedUrlExpiresAt = presignedUrlExpiresAt;
    }
}
