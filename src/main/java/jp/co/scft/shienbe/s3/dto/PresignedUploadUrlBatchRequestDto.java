package jp.co.scft.shienbe.s3.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.util.List;

@Schema(description = "Request for generating presigned upload URLs for multiple files")
public class PresignedUploadUrlBatchRequestDto {

    @NotEmpty(message = "Files list cannot be empty")
    @Valid
    @JsonProperty("files")
    @Schema(description = "List of files to generate presigned URLs for", required = true)
    private List<FileUploadRequest> files;

    public PresignedUploadUrlBatchRequestDto() {
    }

    public PresignedUploadUrlBatchRequestDto(List<FileUploadRequest> files) {
        this.files = files;
    }

    public List<FileUploadRequest> getFiles() {
        return files;
    }

    public void setFiles(List<FileUploadRequest> files) {
        this.files = files;
    }


    @Schema(description = "Individual file upload request")
    public static class FileUploadRequest {
        @JsonProperty("fileName")
        @Schema(description = "The original file name with extension", required = true)
        private String fileName;

        @JsonProperty("contentType")
        @Schema(description = "The MIME type of the file", required = true)
        private String contentType;

        public FileUploadRequest() {
        }

        public FileUploadRequest(String fileName, String contentType) {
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
}

