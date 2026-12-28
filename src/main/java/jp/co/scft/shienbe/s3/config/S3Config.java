package jp.co.scft.shienbe.s3.config;

import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.Arrays;
import java.util.List;

@ApplicationScoped
public class S3Config {

    @ConfigProperty(name = "s3.bucket.name")
    String bucketName;

    @ConfigProperty(name = "s3.presigned-url.expiration-minutes", defaultValue = "60")
    Integer presignedUrlExpirationMinutes;

    @ConfigProperty(name = "s3.presigned-url.refresh-buffer-minutes", defaultValue = "1")
    Integer presignedUrlRefreshBufferMinutes;

    @ConfigProperty(name = "s3.allowed-file-extensions", defaultValue = "jpg,jpeg,png,gif,webp")
    String allowedFileExtensions;

    @ConfigProperty(name = "s3.max-file-size-mb", defaultValue = "10")
    Integer maxFileSizeMb;

    public String getBucketName() {
        return bucketName;
    }

    public Integer getPresignedUrlExpirationMinutes() {
        return presignedUrlExpirationMinutes;
    }

    public Integer getPresignedUrlRefreshBufferMinutes() {
        return presignedUrlRefreshBufferMinutes;
    }

    public List<String> getAllowedFileExtensions() {
        return Arrays.asList(allowedFileExtensions.toLowerCase().split(","));
    }

    public Integer getMaxFileSizeMb() {
        return maxFileSizeMb;
    }

    public long getMaxFileSizeBytes() {
        return maxFileSizeMb * 1024L * 1024L;
    }
}

