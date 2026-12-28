package jp.co.scft.shienbe.canned.model;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

public class MyTempCannedMessage {
    private Long cannedId;
    private Long userId;
    private String groupType; // Default 'my Temp'
    private LocalDateTime createdAt;
    private Integer position;
    private String japaneseText;
    private String nativeText;

    public MyTempCannedMessage() {}

    public MyTempCannedMessage(Long cannedId, Long userId, String groupType, 
                               LocalDateTime createdAt, Integer position, 
                               String japaneseText, String nativeText) {
        this.cannedId = cannedId;
        this.userId = userId;
        this.groupType = groupType;
        this.createdAt = createdAt;
        this.position = position;
        this.japaneseText = japaneseText;
        this.nativeText = nativeText;
    }

    public Long getCannedId() {
        return cannedId;
    }

    public void setCannedId(Long cannedId) {
        this.cannedId = cannedId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getGroupType() {
        return groupType;
    }

    public void setGroupType(String groupType) {
        this.groupType = groupType;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Integer getPosition() {
        return position;
    }

    public void setPosition(Integer position) {
        this.position = position;
    }

    public String getJapaneseText() {
        return japaneseText;
    }

    public void setJapaneseText(String japaneseText) {
        this.japaneseText = japaneseText;
    }

    public String getNativeText() {
        return nativeText;
    }

    public void setNativeText(String nativeText) {
        this.nativeText = nativeText;
    }
}
