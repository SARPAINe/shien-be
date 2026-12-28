package jp.co.scft.shienbe.user;

import java.util.List;

import jakarta.ws.rs.container.ContainerRequestContext;
import jp.co.scft.shienbe.s3.dto.PresignedUploadUrlRequestDto;
import jp.co.scft.shienbe.s3.dto.PresignedUploadUrlResponseDto;
import jp.co.scft.shienbe.s3.service.S3Service;
import jp.co.scft.shienbe.user.dto.UserCreateDto;
import jp.co.scft.shienbe.user.dto.UserProfileImageUpdateDto;
import jp.co.scft.shienbe.user.dto.UserUpdateDto;
import jp.co.scft.shienbe.user.dto.UserDto;
import jp.co.scft.shienbe.common.response.ApiResponse;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jp.co.scft.shienbe.user.service.UserServiceInterface;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.parameters.RequestBody;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("/api/v1/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Users", description = "User management operations")
public class UserResource {

    @Inject
    UserServiceInterface userService;

    @Inject
    jp.co.scft.shienbe.user.service.UserImageService userImageService;

    @Inject
    S3Service s3Service;

    @Inject
    ContainerRequestContext requestContext;

    @GET
    @Operation(summary = "Get all users", description = "Retrieve a list of all users")
    @APIResponses(value = {
            @APIResponse(responseCode = "200", description = "Users retrieved successfully")
    })
    public Response getAllUsers() {
        List<UserDto> userDtos = userService.getAllUsers();
        ApiResponse<List<UserDto>> response = ApiResponse.success(userDtos);
        return Response.ok(response).build();
    }

    @GET
    @Path("/{id}")
    @Operation(summary = "Get user by ID", description = "Retrieve a specific user by their ID")
    @APIResponses(value = {
            @APIResponse(responseCode = "200", description = "User retrieved successfully"),
            @APIResponse(responseCode = "404", description = "User not found")
    })
    public Response getUserById(
            @Parameter(description = "User ID", required = true)
            @PathParam("id") Long id) {
        UserDto userDto = userService.getUserById(id);
        ApiResponse<UserDto> response = ApiResponse.success(userDto);
        return Response.ok(response).build();
    }

    @POST
    @Operation(summary = "Create user", description = "Create a new user")
    @APIResponses(value = {
            @APIResponse(responseCode = "201", description = "User created successfully"),
            @APIResponse(responseCode = "400", description = "Invalid input")
    })
    public Response createUser(
            @RequestBody(description = "User creation data", required = true,
                    content = @Content(schema = @Schema(implementation = UserCreateDto.class)))
            UserCreateDto userCreateDto) {
        UserDto createdUser = userService.createUser(userCreateDto);
        ApiResponse<UserDto> response = ApiResponse.success(201, "User created successfully", createdUser);
        return Response.status(Response.Status.CREATED).entity(response).build();
    }

    @PUT
    @Path("/{id}")
    @Operation(summary = "Update user", description = "Update an existing user's information")
    @APIResponses(value = {
            @APIResponse(responseCode = "200", description = "User updated successfully"),
            @APIResponse(responseCode = "404", description = "User not found"),
            @APIResponse(responseCode = "400", description = "Invalid input")
    })
    public Response updateUser(
            @Parameter(description = "User ID", required = true)
            @PathParam("id") Long id,
            @RequestBody(description = "User update data", required = true,
                    content = @Content(schema = @Schema(implementation = UserUpdateDto.class)))
            UserUpdateDto userUpdateDto) {
        System.out.println("Updating user with ID: " + id);
        UserDto updatedUser = userService.updateUser(id, userUpdateDto);
        ApiResponse<UserDto> response = ApiResponse.success("User updated successfully", updatedUser);
        return Response.ok(response).build();
    }

    @DELETE
    @Path("/{id}")
    @Operation(summary = "Delete user", description = "Delete a user by ID")
    @APIResponses(value = {
            @APIResponse(responseCode = "200", description = "User deleted successfully"),
            @APIResponse(responseCode = "404", description = "User not found")
    })
    public Response deleteUser(
            @Parameter(description = "User ID", required = true)
            @PathParam("id") Long id) {
        userService.deleteUser(id);
        ApiResponse<Object> response = ApiResponse.success("User deleted successfully", null);
        return Response.ok(response).build();
    }

    @POST
    @Path("/profile/image/presigned-url")
    @Operation(summary = "Generate presigned URL for profile image upload", 
               description = "Generate a presigned URL to upload profile image directly to S3")
    @APIResponses(value = {
            @APIResponse(responseCode = "200", description = "Presigned URL generated successfully"),
            @APIResponse(responseCode = "400", description = "Invalid file type or request"),
            @APIResponse(responseCode = "401", description = "Unauthorized")
    })
    public Response generateProfileImagePresignedUrl(
            @RequestBody(description = "Presigned URL request", required = true,
                    content = @Content(schema = @Schema(implementation = PresignedUploadUrlRequestDto.class)))
            PresignedUploadUrlRequestDto request) {
        
        // Generate presigned URL using S3 service
        PresignedUploadUrlResponseDto presignedUrlResponse = s3Service.generatePresignedUploadUrl(
                request.getFileName(), 
                request.getContentType()
        );
        
        ApiResponse<PresignedUploadUrlResponseDto> response = ApiResponse.success(
                "Presigned URL generated successfully", 
                presignedUrlResponse
        );
        return Response.ok(response).build();
    }

    @PUT
    @Path("/profile/image")
    @Operation(summary = "Update user profile image", 
               description = "Update user profile image after uploading to S3 using presigned URL")
    @APIResponses(value = {
            @APIResponse(responseCode = "200", description = "Profile image updated successfully"),
            @APIResponse(responseCode = "400", description = "Invalid image key"),
            @APIResponse(responseCode = "401", description = "Unauthorized"),
            @APIResponse(responseCode = "404", description = "User not found")
    })
    public Response updateProfileImage(
            @RequestBody(description = "Profile image update data", required = true,
                    content = @Content(schema = @Schema(implementation = UserProfileImageUpdateDto.class)))
            UserProfileImageUpdateDto updateDto) {
        
        // Get user ID from request context (set by auth filter)
        Long userId = (Long) requestContext.getProperty("user_id");
        
        // Update user profile image
        User updatedUser = userImageService.updateUserProfileImage(userId, updateDto.imageKey());
        
        // Convert to DTO
        UserDto userDto = UserDto.from(updatedUser);
        
        ApiResponse<UserDto> response = ApiResponse.success(
                "Profile image updated successfully", 
                userDto
        );
        return Response.ok(response).build();
    }
}