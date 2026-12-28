package jp.co.scft.shienbe.s3.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.util.List;

@Schema(description = "Response containing multiple presigned upload URLs")
public class PresignedUploadUrlBatchResponseDto {

    @JsonProperty("files")
    @Schema(description = "List of presigned upload URLs and their corresponding image keys")
    private List<PresignedUploadUrlResponseDto> files;

    @JsonProperty("totalFiles")
    @Schema(description = "Total number of files")
    private Integer totalFiles;

    public PresignedUploadUrlBatchResponseDto() {
    }

    public PresignedUploadUrlBatchResponseDto(List<PresignedUploadUrlResponseDto> files) {
        this.files = files;
        this.totalFiles = files != null ? files.size() : 0;
    }

    public List<PresignedUploadUrlResponseDto> getFiles() {
        return files;
    }

    public void setFiles(List<PresignedUploadUrlResponseDto> files) {
        this.files = files;
        this.totalFiles = files != null ? files.size() : 0;
    }

    public Integer getTotalFiles() {
        return totalFiles;
    }

    public void setTotalFiles(Integer totalFiles) {
        this.totalFiles = totalFiles;
    }
}

