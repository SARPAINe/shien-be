package jp.co.scft.shienbe.reviewtext.model;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

public class ReviewText {
    private Long reviewId;
    private Long messageId;
    private Long userId;
    private String reviewText;
    private String status;
    private LocalDateTime registeredAt;
    private LocalDateTime updatedAt;

    public ReviewText() {
    }

    public ReviewText(Long reviewId, Long messageId, Long userId, String reviewText, 
                      String status, LocalDateTime registeredAt, LocalDateTime updatedAt) {
        this.reviewId = reviewId;
        this.messageId = messageId;
        this.userId = userId;
        this.reviewText = reviewText;
        this.status = status;
        this.registeredAt = registeredAt;
        this.updatedAt = updatedAt;
    }

    public Long getReviewId() {
        return reviewId;
    }

    public void setReviewId(Long reviewId) {
        this.reviewId = reviewId;
    }

    public Long getMessageId() {
        return messageId;
    }

    public void setMessageId(Long messageId) {
        this.messageId = messageId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getReviewText() {
        return reviewText;
    }

    public void setReviewText(String reviewText) {
        this.reviewText = reviewText;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getRegisteredAt() {
        return registeredAt;
    }

    public void setRegisteredAt(LocalDateTime registeredAt) {
        this.registeredAt = registeredAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
