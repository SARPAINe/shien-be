package jp.co.scft.shienbe.s3.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "Response containing presigned upload URL and image key")
public class PresignedUploadUrlResponseDto {

    @JsonProperty("uploadUrl")
    @Schema(description = "The presigned URL for uploading the file directly to S3")
    private String uploadUrl;

    @JsonProperty("imageKey")
    @Schema(description = "The S3 key where the file will be stored. Store this in your database.")
    private String imageKey;

    @JsonProperty("expirationMinutes")
    @Schema(description = "The number of minutes until the upload URL expires")
    private Integer expirationMinutes;

    @JsonProperty("contentType")
    @Schema(description = "The content type that should be used when uploading")
    private String contentType;

    public PresignedUploadUrlResponseDto() {
    }

    public PresignedUploadUrlResponseDto(String uploadUrl, String imageKey, Integer expirationMinutes, String contentType) {
        this.uploadUrl = uploadUrl;
        this.imageKey = imageKey;
        this.expirationMinutes = expirationMinutes;
        this.contentType = contentType;
    }

    public String getUploadUrl() {
        return uploadUrl;
    }

    public void setUploadUrl(String uploadUrl) {
        this.uploadUrl = uploadUrl;
    }

    public String getImageKey() {
        return imageKey;
    }

    public void setImageKey(String imageKey) {
        this.imageKey = imageKey;
    }

    public Integer getExpirationMinutes() {
        return expirationMinutes;
    }

    public void setExpirationMinutes(Integer expirationMinutes) {
        this.expirationMinutes = expirationMinutes;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }
}

