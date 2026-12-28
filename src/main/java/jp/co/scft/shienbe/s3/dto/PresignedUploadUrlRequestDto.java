package jp.co.scft.shienbe.s3.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "Request for generating a presigned upload URL")
public class PresignedUploadUrlRequestDto {

    @NotBlank(message = "File name is required")
    @JsonProperty("fileName")
    @Schema(description = "The original file name with extension", required = true)
    private String fileName;

    @NotBlank(message = "Content type is required")
    @JsonProperty("contentType")
    @Schema(description = "The MIME type of the file", required = true)
    private String contentType;

    public PresignedUploadUrlRequestDto() {
    }

    public PresignedUploadUrlRequestDto(String fileName, String contentType) {
        this.fileName = fileName;
        this.contentType = contentType;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }
}

