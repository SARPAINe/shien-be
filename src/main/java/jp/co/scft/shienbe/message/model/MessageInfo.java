package jp.co.scft.shienbe.message.model;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.Instant;
import java.time.LocalDateTime;

public class MessageInfo {
    private Long messageId;
    private Long roomId;
    private Long roomSeq;
    private Long senderUserId;
    private String firstName;
    private String lastName;
    private String avatarUrl;
    private LocalDateTime presignedUrlExpiresAt;
    private String japaneseText;
    private String vietnameseText;
    private String indonesianText;
    private String tagalogText;
    private String senderLanguage;
    private Integer messageSeen;
    private LocalDateTime createdAt;

    private Integer isDeleted;
    private String deletedText;
    private String metadata;

    public MessageInfo() {
    }

    public MessageInfo(Long messageId, Long roomId, Long roomSeq, Long senderUserId, String firstName,
                       String lastName, String avatarUrl, LocalDateTime presignedUrlExpiresAt, String japaneseText, String vietnameseText,
                       String indonesianText, String tagalogText, String senderLanguage, LocalDateTime createdAt,
                       Integer messageSeen, Integer isDeleted, String deletedText, String metadata) {
        this.messageId = messageId;
        this.roomId = roomId;
        this.roomSeq = roomSeq;
        this.senderUserId = senderUserId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.avatarUrl = avatarUrl;
        this.presignedUrlExpiresAt = presignedUrlExpiresAt;
        this.japaneseText = japaneseText;
        this.vietnameseText = vietnameseText;
        this.indonesianText = indonesianText;
        this.tagalogText = tagalogText;
        this.senderLanguage = senderLanguage;
        this.messageSeen = messageSeen;
        this.createdAt = createdAt;
        this.isDeleted = isDeleted;
        this.deletedText = deletedText;
        this.metadata = metadata;
    }

    public Long getMessageId() {
        return messageId;
    }

    public void setMessageId(Long messageId) {
        this.messageId = messageId;
    }

    public Long getRoomId() {
        return roomId;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
    }

    public Long getRoomSeq() {
        return roomSeq;
    }

    public void setRoomSeq(Long roomSeq) {
        this.roomSeq = roomSeq;
    }

    public Long getSenderUserId() {
        return senderUserId;
    }

    public void setSenderUserId(Long senderUserId) {
        this.senderUserId = senderUserId;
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

    public LocalDateTime getPresignedUrlExpiresAt() {
        return presignedUrlExpiresAt;
    }

    public void setPresignedUrlExpiresAt(LocalDateTime presignedUrlExpiresAt) {
        this.presignedUrlExpiresAt = presignedUrlExpiresAt;
    }

    public String getJapaneseText() {
        return japaneseText;
    }

    public void setJapaneseText(String japaneseText) {
        this.japaneseText = japaneseText;
    }

    public String getVietnameseText() {
        return vietnameseText;
    }

    public void setVietnameseText(String vietnameseText) {
        this.vietnameseText = vietnameseText;
    }

    public String getIndonesianText() {
        return indonesianText;
    }

    public void setIndonesianText(String indonesianText) {
        this.indonesianText = indonesianText;
    }

    public String getTagalogText() {
        return tagalogText;
    }

    public void setTagalogText(String tagalogText) {
        this.tagalogText = tagalogText;
    }

    public String getSenderLanguage() {
        return senderLanguage;
    }

    public void setSenderLanguage(String senderLanguage) {
        this.senderLanguage = senderLanguage;
    }

    public Integer getMessageSeen() {
        return messageSeen;
    }

    public void setMessageSeen(Integer messageSeen) {
        this.messageSeen = messageSeen;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Integer getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
    }

    public String getDeletedText() {
        return deletedText;
    }

    public void setDeletedText(String deletedText) {
        this.deletedText = deletedText;
    }

    public String getMetadata() {
        return metadata;
    }

    public void setMetadata(String metadata) {
        this.metadata = metadata;
    }
}

