package jp.co.scft.shienbe.canned.model;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

public class RecentCannedMessage {
    private Long id;
    private Long userId;
    private Long systemCannedId;
    private Long myTempCannedId;
    private LocalDateTime usedAt;
    private Boolean isSystem;

    public RecentCannedMessage() {}

    public RecentCannedMessage(Long id, Long userId, Long systemCannedId, Long myTempCannedId, 
                               LocalDateTime usedAt, Boolean isSystem) {
        this.id = id;
        this.userId = userId;
        this.systemCannedId = systemCannedId;
        this.myTempCannedId = myTempCannedId;
        this.usedAt = usedAt;
        this.isSystem = isSystem;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getSystemCannedId() {
        return systemCannedId;
    }

    public void setSystemCannedId(Long systemCannedId) {
        this.systemCannedId = systemCannedId;
    }

    public Long getMyTempCannedId() {
        return myTempCannedId;
    }

    public void setMyTempCannedId(Long myTempCannedId) {
        this.myTempCannedId = myTempCannedId;
    }

    public LocalDateTime getUsedAt() {
        return usedAt;
    }

    public void setUsedAt(LocalDateTime usedAt) {
        this.usedAt = usedAt;
    }

    public Boolean getIsSystem() {
        return isSystem;
    }

    public void setIsSystem(Boolean isSystem) {
        this.isSystem = isSystem;
    }
}
