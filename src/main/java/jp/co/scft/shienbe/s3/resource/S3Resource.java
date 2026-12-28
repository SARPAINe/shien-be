package jp.co.scft.shienbe.s3.resource;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jp.co.scft.shienbe.common.response.ApiResponse;
import jp.co.scft.shienbe.s3.config.S3Config;
import jp.co.scft.shienbe.s3.dto.ImageUploadResponseDto;
import jp.co.scft.shienbe.s3.dto.PresignedUploadUrlBatchRequestDto;
import jp.co.scft.shienbe.s3.dto.PresignedUploadUrlBatchResponseDto;
import jp.co.scft.shienbe.s3.dto.PresignedUploadUrlRequestDto;
import jp.co.scft.shienbe.s3.dto.PresignedUploadUrlResponseDto;
import jp.co.scft.shienbe.s3.dto.PresignedUrlRequestDto;
import jp.co.scft.shienbe.s3.dto.PresignedUrlResponseDto;
import jp.co.scft.shienbe.s3.exception.InvalidFileException;
import jp.co.scft.shienbe.s3.exception.S3UploadException;
import jp.co.scft.shienbe.s3.service.S3Service;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.parameters.RequestBody;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.jboss.logging.Logger;
import org.jboss.resteasy.reactive.multipart.FileUpload;

import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

@Path("/api/v1/s3")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "S3 Image Management", description = "APIs for uploading images to S3, generating presigned URLs, and managing image files")
public class S3Resource {

    private static final Logger LOG = Logger.getLogger(S3Resource.class);

    @Inject
    S3Service s3Service;

    @Inject
    S3Config s3Config;

    @POST
    @Path("/upload")
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Operation(
            summary = "Upload an image to S3",
            description = "Upload an image file to S3 bucket. Returns the image key and a presigned URL for immediate access. " +
                    "The image key should be stored in your database for future reference."
    )
    @APIResponses(value = {
            @APIResponse(
                    responseCode = "200",
                    description = "Image uploaded successfully",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON,
                            schema = @Schema(implementation = ImageUploadResponseDto.class)
                    )
            ),
            @APIResponse(
                    responseCode = "400",
                    description = "Invalid file - wrong type, too large, or missing file",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON)
            ),
            @APIResponse(
                    responseCode = "500",
                    description = "Internal server error - failed to upload to S3",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON)
            )
    })
    public Response uploadImage(
            @Parameter(
                    description = "Image file to upload (jpg, jpeg, png, gif, webp). Maximum size: 10MB by default.",
                    required = true
            )
            @NotNull(message = "File is required")
            @org.jboss.resteasy.reactive.RestForm("file")
            FileUpload file) {

        try {
            LOG.infof("Uploading image: %s, size: %d bytes, content-type: %s",
                    file.fileName(), file.size(), file.contentType());

            // Validate content type
            if (!isValidImageContentType(file.contentType())) {
                return Response.status(Response.Status.BAD_REQUEST)
                        .entity(ApiResponse.error(400, "Invalid content type. Only image files are allowed."))
                        .build();
            }

            // Upload to S3
            try (InputStream inputStream = new FileInputStream(file.uploadedFile().toFile())) {
                String s3Key = s3Service.uploadImage(
                        inputStream,
                        file.fileName(),
                        file.contentType(),
                        file.size()
                );

                // Generate presigned URL for immediate access
                String presignedUrl = s3Service.generatePresignedUrl(s3Key);

                ImageUploadResponseDto response = new ImageUploadResponseDto(
                        s3Key,
                        presignedUrl,
                        s3Config.getBucketName(),
                        file.fileName()
                );

                return Response.ok(ApiResponse.success(response)).build();
            }

        } catch (InvalidFileException e) {
            LOG.error("Invalid file error: " + e.getMessage());
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(ApiResponse.error(400, e.getMessage()))
                    .build();

        } catch (S3UploadException e) {
            LOG.error("S3 upload error: " + e.getMessage(), e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error(500, "Failed to upload image"))
                    .build();

        } catch (Exception e) {
            LOG.error("Unexpected error during image upload", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error(500, "An unexpected error occurred"))
                    .build();
        }
    }

    @POST
    @Path("/presigned-upload-url")
    @Operation(
            summary = "Generate presigned upload URL for direct S3 upload",
            description = "Generate a presigned URL that allows frontend clients to upload images directly to S3 " +
                    "without going through the backend. This is the recommended approach for production. " +
                    "Frontend should: 1) Call this endpoint to get upload URL and imageKey, " +
                    "2) PUT the file to the upload URL with matching Content-Type header, " +
                    "3) Store the imageKey in your database for later retrieval. " +
                    "URL expiration time is configured on the server."
    )
    @APIResponses(value = {
            @APIResponse(
                    responseCode = "200",
                    description = "Presigned upload URL generated successfully",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON,
                            schema = @Schema(implementation = PresignedUploadUrlResponseDto.class)
                    )
            ),
            @APIResponse(
                    responseCode = "400",
                    description = "Invalid request - wrong file type or missing required fields",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON)
            ),
            @APIResponse(
                    responseCode = "500",
                    description = "Internal server error",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON)
            )
    })
    public Response generatePresignedUploadUrl(
            @Valid @NotNull
            @RequestBody(
                    description = "Request containing file name and content type",
                    content = @Content(schema = @Schema(implementation = PresignedUploadUrlRequestDto.class))
            )
            PresignedUploadUrlRequestDto request) {

        try {
            LOG.infof("Generating presigned upload URL for file: %s, content-type: %s",
                    request.getFileName(), request.getContentType());

            PresignedUploadUrlResponseDto response = s3Service.generatePresignedUploadUrl(
                    request.getFileName(),
                    request.getContentType()
            );

            return Response.ok(ApiResponse.success(response)).build();

        } catch (InvalidFileException e) {
            LOG.error("Invalid file error: " + e.getMessage());
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(ApiResponse.error(400, e.getMessage()))
                    .build();

        } catch (S3UploadException e) {
            LOG.error("Error generating presigned upload URL: " + e.getMessage(), e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error(500, "Failed to generate presigned upload URL"))
                    .build();

        } catch (Exception e) {
            LOG.error("Unexpected error generating presigned upload URL", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error(500, "An unexpected error occurred"))
                    .build();
        }
    }

    @POST
    @Path("/presigned-upload-url/batch")
    @Operation(
            summary = "Generate presigned upload URLs for multiple files (batch)",
            description = "Generate presigned URLs for multiple files at once. Perfect for message attachments " +
                    "where users can send multiple images. Returns a list of presigned URLs and image keys."
    )
    @APIResponses(value = {
            @APIResponse(
                    responseCode = "200",
                    description = "Presigned upload URLs generated successfully",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON,
                            schema = @Schema(implementation = PresignedUploadUrlBatchResponseDto.class)
                    )
            ),
            @APIResponse(
                    responseCode = "400",
                    description = "Invalid request - wrong file type or missing required fields",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON)
            ),
            @APIResponse(
                    responseCode = "500",
                    description = "Internal server error",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON)
            )
    })
    public Response generatePresignedUploadUrlBatch(
            @Valid @NotNull
            @RequestBody(
                    description = "Request containing list of files with names and content types",
                    content = @Content(schema = @Schema(implementation = PresignedUploadUrlBatchRequestDto.class))
            )
            PresignedUploadUrlBatchRequestDto request) {

        try {
            LOG.infof("Generating presigned upload URLs for %d files", request.getFiles().size());

            PresignedUploadUrlBatchResponseDto response = s3Service.generatePresignedUploadUrlBatch(
                    request.getFiles()
            );

            return Response.ok(ApiResponse.success(response)).build();

        } catch (InvalidFileException e) {
            LOG.error("Invalid file error: " + e.getMessage());
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(ApiResponse.error(400, e.getMessage()))
                    .build();

        } catch (S3UploadException e) {
            LOG.error("Error generating presigned upload URLs: " + e.getMessage(), e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error(500, "Failed to generate presigned upload URLs"))
                    .build();

        } catch (Exception e) {
            LOG.error("Unexpected error generating presigned upload URLs", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error(500, "An unexpected error occurred"))
                    .build();
        }
    }

    @POST
    @Path("/presigned-url")
    @Operation(
            summary = "Generate presigned URL for an image",
            description = "Generate a time-limited presigned URL for accessing a private S3 object. " +
                    "The URL allows temporary access without requiring AWS credentials. " +
                    "The URL allows temporary access without requiring AWS credentials. " +
                    "URL expiration time is configured on the server."
    )
    @APIResponses(value = {
            @APIResponse(
                    responseCode = "200",
                    description = "Presigned URL generated successfully",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON,
                            schema = @Schema(implementation = PresignedUrlResponseDto.class)
                    )
            ),
            @APIResponse(
                    responseCode = "400",
                    description = "Invalid request - missing or invalid image key",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON)
            ),
            @APIResponse(
                    responseCode = "404",
                    description = "Image not found in S3",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON)
            ),
            @APIResponse(
                    responseCode = "500",
                    description = "Internal server error",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON)
            )
    })
    public Response generatePresignedUrl(
            @Valid @NotNull
            @RequestBody(
                    description = "Request containing the image key",
                    content = @Content(schema = @Schema(implementation = PresignedUrlRequestDto.class))
            )
            PresignedUrlRequestDto request) {

        try {
            LOG.infof("Generating presigned URL for key: %s", request.getImageKey());

            // Check if object exists
            if (!s3Service.objectExists(request.getImageKey())) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(ApiResponse.error(404, "Image not found"))
                        .build();
            }

            String presignedUrl = s3Service.generatePresignedUrl(request.getImageKey());

            PresignedUrlResponseDto response = new PresignedUrlResponseDto(
                    presignedUrl,
                    request.getImageKey(),
                    s3Config.getPresignedUrlExpirationMinutes()
            );

            return Response.ok(ApiResponse.success(response)).build();

        } catch (S3UploadException e) {
            LOG.error("Error generating presigned URL: " + e.getMessage(), e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error(500, "Failed to generate presigned URL"))
                    .build();

        } catch (Exception e) {
            LOG.error("Unexpected error generating presigned URL", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error(500, "An unexpected error occurred"))
                    .build();
        }
    }

    @GET
    @Path("/presigned-url/{imageKey}")
    @Operation(
            summary = "Generate presigned URL (GET method)",
            description = "Generate a time-limited presigned URL for accessing a private S3 object using GET method. " +
                    "Useful for simple URL-based access."
    )
    @APIResponses(value = {
            @APIResponse(
                    responseCode = "200",
                    description = "Presigned URL generated successfully",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON,
                            schema = @Schema(implementation = PresignedUrlResponseDto.class)
                    )
            ),
            @APIResponse(
                    responseCode = "404",
                    description = "Image not found in S3",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON)
            ),
            @APIResponse(
                    responseCode = "500",
                    description = "Internal server error",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON)
            )
    })
    public Response generatePresignedUrlGet(
            @Parameter(
                    description = "The S3 key of the image (URL encoded if contains special characters)",
                    required = true,
                    example = "images/1699876543210/123e4567-e89b-12d3-a456-426614174000.jpg"
            )
            @PathParam("imageKey") String imageKey) {

        try {
            // Decode the image key (in case it's URL encoded)
            String decodedKey = java.net.URLDecoder.decode(imageKey, StandardCharsets.UTF_8);

            LOG.infof("Generating presigned URL for key: %s", decodedKey);

            // Check if object exists
            if (!s3Service.objectExists(decodedKey)) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(ApiResponse.error(404, "Image not found"))
                        .build();
            }

            String presignedUrl = s3Service.generatePresignedUrl(decodedKey);

            PresignedUrlResponseDto response = new PresignedUrlResponseDto(
                    presignedUrl,
                    decodedKey,
                    s3Config.getPresignedUrlExpirationMinutes()
            );

            return Response.ok(ApiResponse.success(response)).build();

        } catch (S3UploadException e) {
            LOG.error("Error generating presigned URL: " + e.getMessage(), e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error(500, "Failed to generate presigned URL"))
                    .build();

        } catch (Exception e) {
            LOG.error("Unexpected error generating presigned URL", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error(500, "An unexpected error occurred"))
                    .build();
        }
    }

    @DELETE
    @Path("/{imageKey}")
    @Operation(
            summary = "Delete an image from S3",
            description = "Permanently delete an image from the S3 bucket. This action cannot be undone."
    )
    @APIResponses(value = {
            @APIResponse(
                    responseCode = "200",
                    description = "Image deleted successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON)
            ),
            @APIResponse(
                    responseCode = "404",
                    description = "Image not found in S3",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON)
            ),
            @APIResponse(
                    responseCode = "500",
                    description = "Internal server error - failed to delete image",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON)
            )
    })
    public Response deleteImage(
            @Parameter(
                    description = "The S3 key of the image to delete (URL encoded if contains special characters)",
                    required = true,
                    example = "images/1699876543210/123e4567-e89b-12d3-a456-426614174000.jpg"
            )
            @PathParam("imageKey") String imageKey) {

        try {
            // Decode the image key (in case it's URL encoded)
            String decodedKey = java.net.URLDecoder.decode(imageKey, StandardCharsets.UTF_8);

            LOG.infof("Deleting image: %s", decodedKey);

            // Check if object exists
            if (!s3Service.objectExists(decodedKey)) {
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(ApiResponse.error(404, "Image not found"))
                        .build();
            }

            s3Service.deleteObject(decodedKey);

            return Response.ok(ApiResponse.success("Image deleted successfully")).build();

        } catch (S3UploadException e) {
            LOG.error("Error deleting image: " + e.getMessage(), e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error(500, "Failed to delete image"))
                    .build();

        } catch (Exception e) {
            LOG.error("Unexpected error deleting image", e);
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(ApiResponse.error(500, "An unexpected error occurred"))
                    .build();
        }
    }

    private boolean isValidImageContentType(String contentType) {
        if (contentType == null) {
            return false;
        }
        return contentType.startsWith("image/");
    }
}

