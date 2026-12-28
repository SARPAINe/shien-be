package jp.co.scft.shienbe.room.model;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

public class RoomInfo {
    private Long roomId;
    private String roomName;
    private LocalDateTime roomCreatedAt;
    private LocalDateTime firstMessageAt;
    private Long lastMessageId;
    private LocalDateTime lastMessageAt;
    private Long lastRoomSeq;
    private Long messageCount;
    private Long memberCount;
    private String metadata;    // TODO: Need to change this to json
    private String lastMessageNativeText;
    private Long lastReadMessageRoomSeq;
    private LocalDateTime joinedAt;
    private Long lastMessageImageCount;
    private String lastMessageOriginalText;
    private Long lastMessageSenderId;
    private String lastMessageSenderFirstName;
    private String lastMessageSenderLastName;
    private String presignedUrl;  // presigned URL for room avatar
    private LocalDateTime presignedUrlExpiresAt;  // expiration time for presigned URL

    public RoomInfo() {
    }

    public RoomInfo(Long roomId, String roomName, LocalDateTime roomCreatedAt, LocalDateTime firstMessageAt, Long lastMessageId,
                    LocalDateTime lastMessageAt, Long lastRoomSeq, Long messageCount, Long memberCount,
                    String metadata, String lastMessageNativeText, Long lastReadMessageRoomSeq, LocalDateTime joinedAt,
                    Long lastMessageImageCount, String lastMessageOriginalText, Long lastMessageSenderId,
                    String lastMessageSenderFirstName, String lastMessageSenderLastName, String presignedUrl, LocalDateTime presignedUrlExpiresAt) {

        this.roomId = roomId;
        this.roomName = roomName;
        this.roomCreatedAt = roomCreatedAt;
        this.firstMessageAt = firstMessageAt;
        this.lastMessageId = lastMessageId;
        this.lastMessageAt = lastMessageAt;
        this.lastRoomSeq = lastRoomSeq;
        this.messageCount = messageCount;
        this.memberCount = memberCount;
        this.metadata = metadata;
        this.lastMessageNativeText = lastMessageNativeText;
        this.lastReadMessageRoomSeq = lastReadMessageRoomSeq;
        this.joinedAt = joinedAt;
        this.lastMessageImageCount = lastMessageImageCount;
        this.lastMessageOriginalText = lastMessageOriginalText;
        this.lastMessageSenderId = lastMessageSenderId;
        this.lastMessageSenderFirstName = lastMessageSenderFirstName;
        this.lastMessageSenderLastName = lastMessageSenderLastName;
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

    public LocalDateTime getRoomCreatedAt() {
        return roomCreatedAt;
    }

    public void setRoomCreatedAt(LocalDateTime roomCreatedAt) {
        this.roomCreatedAt = roomCreatedAt;
    }

    public LocalDateTime getFirstMessageAt() {
        return firstMessageAt;
    }

    public void setFirstMessageAt(LocalDateTime firstMessageAt) {
        this.firstMessageAt = firstMessageAt;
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

    public Long getLastReadMessageRoomSeq() {
        return lastReadMessageRoomSeq;
    }

    public void setLastReadMessageRoomSeq(Long lastReadMessageRoomSeq) {
        this.lastReadMessageRoomSeq = lastReadMessageRoomSeq;
    }

    public String getLastMessageNativeText() {
        return lastMessageNativeText;
    }

    public void setLastMessageNativeText(String lastMessageNativeText) {
        this.lastMessageNativeText = lastMessageNativeText;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    public void setJoinedAt(LocalDateTime joinedAt) {
        this.joinedAt = joinedAt;
    }

    public Long getLastMessageImageCount() {
        return lastMessageImageCount;
    }

    public void setLastMessageImageCount(Long lastMessageImageCount) {
        this.lastMessageImageCount = lastMessageImageCount;
    }

    public String getLastMessageOriginalText() {
        return lastMessageOriginalText;
    }

    public void setLastMessageOriginalText(String lastMessageOriginalText) {
        this.lastMessageOriginalText = lastMessageOriginalText;
    }

    public Long getLastMessageSenderId() {
        return lastMessageSenderId;
    }

    public void setLastMessageSenderId(Long lastMessageSenderId) {
        this.lastMessageSenderId = lastMessageSenderId;
    }

    public String getLastMessageSenderFirstName() {
        return lastMessageSenderFirstName;
    }

    public void setLastMessageSenderFirstName(String lastMessageSenderFirstName) {
        this.lastMessageSenderFirstName = lastMessageSenderFirstName;
    }

    public String getLastMessageSenderLastName() {
        return lastMessageSenderLastName;
    }

    public void setLastMessageSenderLastName(String lastMessageSenderLastName) {
        this.lastMessageSenderLastName = lastMessageSenderLastName;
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
