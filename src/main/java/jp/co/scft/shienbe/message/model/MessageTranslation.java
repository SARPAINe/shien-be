package jp.co.scft.shienbe.message.model;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

public class MessageTranslation {
    private Long translationId;
    private Long messageId;
    private String japaneseText;
    private String vietnameseText;
    private String indonesianText;
    private String tagalogText;
    private LocalDateTime createdAt;

    public MessageTranslation() {
    }

    public MessageTranslation(Long messageId, String japaneseText, String vietnameseText,
                            String indonesianText, String tagalogText) {
        this.messageId = messageId;
        this.japaneseText = japaneseText;
        this.vietnameseText = vietnameseText;
        this.indonesianText = indonesianText;
        this.tagalogText = tagalogText;
    }

    // Getters and Setters
    public Long getTranslationId() {
        return translationId;
    }

    public void setTranslationId(Long translationId) {
        this.translationId = translationId;
    }

    public Long getMessageId() {
        return messageId;
    }

    public void setMessageId(Long messageId) {
        this.messageId = messageId;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

