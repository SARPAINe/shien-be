package jp.co.scft.shienbe.message.model;

import java.time.LocalDateTime;

public class MemberLastReadMessageSeq {
    private Long userId;
    private String firstName;
    private String lastName;
    private String avatarUrl;
    private String imageKey;
    private LocalDateTime presignedUrlExpiresAt;
    private Long lastReadMessageRoomSeq;

    public MemberLastReadMessageSeq() {
    }

    public MemberLastReadMessageSeq(Long userId, String firstName, String lastName, String romanizedName, String avatarUrl, String imageKey, LocalDateTime presignedUrlExpiresAt, Long lastReadMessageRoomSeq) {
        this.userId = userId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.avatarUrl = avatarUrl;
        this.imageKey = imageKey;
        this.presignedUrlExpiresAt = presignedUrlExpiresAt;
        this.lastReadMessageRoomSeq = lastReadMessageRoomSeq;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public String getImageKey() {
        return imageKey;
    }

    public void setImageKey(String imageKey) {
        this.imageKey = imageKey;
    }

    public LocalDateTime getPresignedUrlExpiresAt() {
        return presignedUrlExpiresAt;
    }

    public void setPresignedUrlExpiresAt(LocalDateTime presignedUrlExpiresAt) {
        this.presignedUrlExpiresAt = presignedUrlExpiresAt;
    }

    public Long getLastReadMessageRoomSeq() {
        return lastReadMessageRoomSeq;
    }

    public void setLastReadMessageRoomSeq(Long lastReadMessageRoomSeq) {
        this.lastReadMessageRoomSeq = lastReadMessageRoomSeq;
    }

    public String getFullName () {
        return firstName + " " + lastName;
    }
}
