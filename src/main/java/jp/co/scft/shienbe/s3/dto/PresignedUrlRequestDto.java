package jp.co.scft.shienbe.s3.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

public class PresignedUrlRequestDto {

    @NotBlank(message = "Image key is required")
    @JsonProperty("imageKey")
    private String imageKey;

    public PresignedUrlRequestDto() {
    }

    public PresignedUrlRequestDto(String imageKey) {
        this.imageKey = imageKey;
    }

    public String getImageKey() {
        return imageKey;
    }

    public void setImageKey(String imageKey) {
        this.imageKey = imageKey;
    }
}

