package jp.co.scft.shienbe.s3.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jp.co.scft.shienbe.s3.config.S3Config;
import jp.co.scft.shienbe.s3.dto.PresignedUploadUrlBatchRequestDto;
import jp.co.scft.shienbe.s3.dto.PresignedUploadUrlBatchResponseDto;
import jp.co.scft.shienbe.s3.dto.PresignedUploadUrlResponseDto;
import jp.co.scft.shienbe.s3.exception.InvalidFileException;
import jp.co.scft.shienbe.s3.exception.S3UploadException;
import org.jboss.logging.Logger;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.io.InputStream;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class S3Service {

    private static final Logger LOG = Logger.getLogger(S3Service.class);

    @Inject
    S3Client s3Client;

    @Inject
    S3Presigner s3Presigner;

    @Inject
    S3Config s3Config;

    /**
     * Upload an image to S3 bucket
     *
     * @param inputStream The input stream of the image
     * @param fileName The original file name
     * @param contentType The content type of the image
     * @param fileSize The size of the file in bytes
     * @return The S3 key of the uploaded image
     */
    public String uploadImage(InputStream inputStream, String fileName, String contentType, long fileSize) {
        validateFile(fileName, fileSize);

        String fileExtension = getFileExtension(fileName);
        String s3Key = generateS3Key(fileExtension);

        try {
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(s3Config.getBucketName())
                    .key(s3Key)
                    .contentType(contentType)
                    .contentLength(fileSize)
                    .build();

            s3Client.putObject(putObjectRequest, RequestBody.fromInputStream(inputStream, fileSize));

            LOG.infof("Successfully uploaded image to S3: %s", s3Key);
            return s3Key;

        } catch (Exception e) {
            LOG.errorf(e, "Failed to upload image to S3: %s", fileName);
            throw new S3UploadException("Failed to upload image to S3", e);
        }
    }

    /**
     * Generate a presigned URL for uploading an image directly to S3
     *
     * @param fileName The original file name
     * @param contentType The content type of the image
     * @return Response containing the presigned upload URL and S3 key
     */
    public PresignedUploadUrlResponseDto generatePresignedUploadUrl(String fileName, String contentType) {
        validateFileType(fileName, contentType);

        Integer expirationMinutes = s3Config.getPresignedUrlExpirationMinutes();

        String fileExtension = getFileExtension(fileName);
        String s3Key = generateS3Key(fileExtension);

        try {
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(s3Config.getBucketName())
                    .key(s3Key)
                    .contentType(contentType)
                    .build();

            PutObjectPresignRequest presignRequest = PutObjectPresignRequest.builder()
                    .signatureDuration(Duration.ofMinutes(expirationMinutes))
                    .putObjectRequest(putObjectRequest)
                    .build();

            PresignedPutObjectRequest presignedRequest = s3Presigner.presignPutObject(presignRequest);

            LOG.infof("Generated presigned upload URL for key: %s, expires in %d minutes", s3Key, expirationMinutes);

            return new PresignedUploadUrlResponseDto(
                    presignedRequest.url().toString(),
                    s3Key,
                    expirationMinutes,
                    contentType
            );

        } catch (Exception e) {
            LOG.errorf(e, "Failed to generate presigned upload URL for file: %s", fileName);
            throw new S3UploadException("Failed to generate presigned upload URL", e);
        }
    }

    /**
     * Generate presigned URLs for multiple files (batch upload)
     *
     * @param fileRequests List of file upload requests
     * @return Response containing list of presigned upload URLs and S3 keys
     */
    public PresignedUploadUrlBatchResponseDto generatePresignedUploadUrlBatch(
            List<PresignedUploadUrlBatchRequestDto.FileUploadRequest> fileRequests) {

        List<PresignedUploadUrlResponseDto> results = new ArrayList<>();

        for (PresignedUploadUrlBatchRequestDto.FileUploadRequest fileRequest : fileRequests) {
            try {
                PresignedUploadUrlResponseDto response = generatePresignedUploadUrl(
                        fileRequest.getFileName(),
                        fileRequest.getContentType()
                );
                results.add(response);
            } catch (Exception e) {
                LOG.errorf(e, "Failed to generate presigned URL for file: %s", fileRequest.getFileName());
                throw new S3UploadException(
                        String.format("Failed to generate presigned URL for file: %s", fileRequest.getFileName()), e);
            }
        }

        LOG.infof("Generated %d presigned upload URLs", results.size());
        return new PresignedUploadUrlBatchResponseDto(results);
    }

    /**
     * Generate a presigned URL for an S3 object
     *
     * @param s3Key The S3 key of the object
     * @return The presigned URL
     */
    public String generatePresignedUrl(String s3Key) {
        Integer expirationMinutes = s3Config.getPresignedUrlExpirationMinutes();

        try {
            GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                    .bucket(s3Config.getBucketName())
                    .key(s3Key)
                    .build();

            GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                    .signatureDuration(Duration.ofMinutes(expirationMinutes))
                    .getObjectRequest(getObjectRequest)
                    .build();

            PresignedGetObjectRequest presignedRequest = s3Presigner.presignGetObject(presignRequest);
            String presignedUrl = presignedRequest.url().toString();

            LOG.infof("Generated presigned URL for key: %s, expires in %d minutes", s3Key, expirationMinutes);
            return presignedUrl;

        } catch (Exception e) {
            LOG.errorf(e, "Failed to generate presigned URL for key: %s", s3Key);
            throw new S3UploadException("Failed to generate presigned URL", e);
        }
    }

    /**
     * Check if an object exists in S3
     *
     * @param s3Key The S3 key to check
     * @return true if the object exists, false otherwise
     */
    public boolean objectExists(String s3Key) {
        try {
            HeadObjectRequest headObjectRequest = HeadObjectRequest.builder()
                    .bucket(s3Config.getBucketName())
                    .key(s3Key)
                    .build();

            s3Client.headObject(headObjectRequest);
            return true;

        } catch (NoSuchKeyException e) {
            return false;
        } catch (Exception e) {
            LOG.errorf(e, "Error checking if object exists: %s", s3Key);
            throw new S3UploadException("Failed to check object existence", e);
        }
    }

    /**
     * Delete an object from S3
     *
     * @param s3Key The S3 key to delete
     */
    public void deleteObject(String s3Key) {
        try {
            DeleteObjectRequest deleteObjectRequest = DeleteObjectRequest.builder()
                    .bucket(s3Config.getBucketName())
                    .key(s3Key)
                    .build();

            s3Client.deleteObject(deleteObjectRequest);
            LOG.infof("Successfully deleted object from S3: %s", s3Key);

        } catch (Exception e) {
            LOG.errorf(e, "Failed to delete object from S3: %s", s3Key);
            throw new S3UploadException("Failed to delete object from S3", e);
        }
    }

    private void validateFile(String fileName, long fileSize) {
        String fileExtension = getFileExtension(fileName);

        if (!s3Config.getAllowedFileExtensions().contains(fileExtension.toLowerCase())) {
            throw new InvalidFileException(
                    String.format("File type '%s' is not allowed. Allowed types: %s",
                            fileExtension, s3Config.getAllowedFileExtensions()));
        }

        if (fileSize > s3Config.getMaxFileSizeBytes()) {
            throw new InvalidFileException(
                    String.format("File size exceeds maximum allowed size of %d MB",
                            s3Config.getMaxFileSizeMb()));
        }
    }

    private void validateFileType(String fileName, String contentType) {
        String fileExtension = getFileExtension(fileName);

        if (!s3Config.getAllowedFileExtensions().contains(fileExtension.toLowerCase())) {
            throw new InvalidFileException(
                    String.format("File type '%s' is not allowed. Allowed types: %s",
                            fileExtension, s3Config.getAllowedFileExtensions()));
        }

        // Validate content type is an image
        if (contentType != null && !contentType.startsWith("image/")) {
            throw new InvalidFileException("Content type must be an image type");
        }
    }

    private String getFileExtension(String fileName) {
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex == -1 || lastDotIndex == fileName.length() - 1) {
            throw new InvalidFileException("File must have a valid extension");
        }
        return fileName.substring(lastDotIndex + 1);
    }

    private String generateS3Key(String fileExtension) {
        String timestamp = String.valueOf(System.currentTimeMillis());
        String uuid = UUID.randomUUID().toString();
        return String.format("images/%s/%s.%s", timestamp, uuid, fileExtension);
    }
}

