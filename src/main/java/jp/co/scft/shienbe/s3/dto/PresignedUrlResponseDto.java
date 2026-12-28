package jp.co.scft.shienbe.s3.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class PresignedUrlResponseDto {

    @JsonProperty("presignedUrl")
    private String presignedUrl;

    @JsonProperty("imageKey")
    private String imageKey;

    @JsonProperty("expiresInMinutes")
    private Integer expiresInMinutes;

    public PresignedUrlResponseDto() {
    }

    public PresignedUrlResponseDto(String presignedUrl, String imageKey, Integer expiresInMinutes) {
        this.presignedUrl = presignedUrl;
        this.imageKey = imageKey;
        this.expiresInMinutes = expiresInMinutes;
    }

    public String getPresignedUrl() {
        return presignedUrl;
    }

    public void setPresignedUrl(String presignedUrl) {
        this.presignedUrl = presignedUrl;
    }

    public String getImageKey() {
        return imageKey;
    }

    public void setImageKey(String imageKey) {
        this.imageKey = imageKey;
    }

    public Integer getExpiresInMinutes() {
        return expiresInMinutes;
    }

    public void setExpiresInMinutes(Integer expiresInMinutes) {
        this.expiresInMinutes = expiresInMinutes;
    }
}

