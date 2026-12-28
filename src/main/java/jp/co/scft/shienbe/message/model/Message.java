package jp.co.scft.shienbe.message.model;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

public class Message {
    private Long messageId;
    private Long roomId;
    private Long roomSeq;
    private Long senderUserId;
    private String body;
    private String senderLanguage;
    private LocalDateTime createdAt;
    private Boolean isDeleted;
    private String deletedText;
    private String metadata;

    public Message() {
    }

    public Message(Long messageId, Long roomId, Long roomSeq, Long senderUserId, String body,
                   LocalDateTime createdAt, Boolean isDeleted, String metadata) {
        this.messageId = messageId;
        this.roomId = roomId;
        this.roomSeq = roomSeq;
        this.senderUserId = senderUserId;
        this.body = body;
        this.createdAt = createdAt;
        this.isDeleted = isDeleted;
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

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public String getSenderLanguage() {
        return senderLanguage;
    }

    public void setSenderLanguage(String senderLanguage) {
        this.senderLanguage = senderLanguage;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Boolean getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Boolean isDeleted) {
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

    public static class MessageImage {
        private Long imageId;
        private Long messageId;
        private String imageKey;
        private String originalName;
        private Integer orderNo;
        private String presignedUrl;
        private LocalDateTime presignedUrlExpiresAt;

        // Constructors
        public MessageImage() {
        }

        public MessageImage(Long messageId, String imageKey, String originalName, Integer orderNo) {
            this.messageId = messageId;
            this.imageKey = imageKey;
            this.originalName = originalName;
            this.orderNo = orderNo;
        }

        // Getters and Setters
        public Long getImageId() {
            return imageId;
        }

        public void setImageId(Long imageId) {
            this.imageId = imageId;
        }

        public Long getMessageId() {
            return messageId;
        }

        public void setMessageId(Long messageId) {
            this.messageId = messageId;
        }

        public String getImageKey() {
            return imageKey;
        }

        public void setImageKey(String imageKey) {
            this.imageKey = imageKey;
        }

        public String getOriginalName() {
            return originalName;
        }

        public void setOriginalName(String originalName) {
            this.originalName = originalName;
        }

        public Integer getOrderNo() {
            return orderNo;
        }

        public void setOrderNo(Integer orderNo) {
            this.orderNo = orderNo;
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
}

