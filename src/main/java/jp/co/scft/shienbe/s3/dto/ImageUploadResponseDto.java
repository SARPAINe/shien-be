package jp.co.scft.shienbe.s3.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ImageUploadResponseDto {

    @JsonProperty("imageKey")
    private String imageKey;

    @JsonProperty("imageUrl")
    private String imageUrl;

    @JsonProperty("bucket")
    private String bucket;

    @JsonProperty("fileName")
    private String fileName;

    public ImageUploadResponseDto() {
    }

    public ImageUploadResponseDto(String imageKey, String imageUrl, String bucket, String fileName) {
        this.imageKey = imageKey;
        this.imageUrl = imageUrl;
        this.bucket = bucket;
        this.fileName = fileName;
    }

    public String getImageKey() {
        return imageKey;
    }

    public void setImageKey(String imageKey) {
        this.imageKey = imageKey;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getBucket() {
        return bucket;
    }

    public void setBucket(String bucket) {
        this.bucket = bucket;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }
}

