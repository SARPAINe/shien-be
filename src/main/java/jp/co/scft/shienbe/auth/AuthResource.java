package jp.co.scft.shienbe.auth;

import jp.co.scft.shienbe.auth.service.AuthServiceInterface;
import jp.co.scft.shienbe.auth.dto.RefreshTokenRequestDto;
import jp.co.scft.shienbe.user.dto.LoginRequestDto;
import jp.co.scft.shienbe.user.dto.LoginResponseDto;
import jp.co.scft.shienbe.user.dto.UpdateStatusRequestDto;
import jp.co.scft.shienbe.user.dto.UserDto;
import jp.co.scft.shienbe.common.response.ApiResponse;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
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

@Path("/api/v1/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Authentication", description = "User authentication and authorization operations")
public class AuthResource {

        @Inject
        AuthServiceInterface authService;

        @Inject
        UserServiceInterface userService;

        /**
         * Login endpoint
         */
        @POST
        @Path("/login")
        @Operation(summary = "User login", description = "Authenticate user and receive access and refresh tokens")
        @APIResponses(value = {
                @APIResponse(responseCode = "200", description = "Login successful",
                        content = @Content(mediaType = MediaType.APPLICATION_JSON,
                                schema = @Schema(implementation = ApiResponse.class))),
                @APIResponse(responseCode = "401", description = "Invalid credentials"),
                @APIResponse(responseCode = "400", description = "Bad request")
        })
        public Response login(
                @RequestBody(description = "Login credentials", required = true,
                        content = @Content(schema = @Schema(implementation = LoginRequestDto.class)))
                LoginRequestDto loginRequest) {
                LoginResponseDto loginResponse = authService.login(loginRequest);
                ApiResponse<LoginResponseDto> response = ApiResponse.success("Login successful", loginResponse);
                return Response.ok(response).build();
        }

        /**
         * Logout endpoint - revokes the provided refresh token
         */
        @POST
        @Path("/logout")
        @Operation(summary = "User logout", description = "Revoke the provided refresh token")
        @APIResponses(value = {
                @APIResponse(responseCode = "200", description = "Logout successful"),
                @APIResponse(responseCode = "400", description = "Refresh token is required")
        })
        public Response logout(
                @RequestBody(description = "Refresh token to revoke", required = true,
                        content = @Content(schema = @Schema(implementation = RefreshTokenRequestDto.class)))
                RefreshTokenRequestDto logoutRequest) {
                if (logoutRequest == null || logoutRequest.refreshToken() == null || logoutRequest.refreshToken().trim().isEmpty()) {
                        ApiResponse<Object> response = ApiResponse.error(400, "Refresh token is required");
                        return Response.status(400).entity(response).build();
                }

                authService.logout(logoutRequest.refreshToken());
                ApiResponse<Object> response = ApiResponse.success("Logout successful", null);
                return Response.ok(response).build();
        }

        /**
         * Logout from all devices endpoint
         */
        @POST
        @Path("/logout-all/{userId}")
        @Operation(summary = "Logout from all devices", description = "Revoke all refresh tokens for a user")
        @APIResponses(value = {
                @APIResponse(responseCode = "200", description = "Logged out from all devices successfully"),
                @APIResponse(responseCode = "404", description = "User not found")
        })
        public Response logoutFromAllDevices(
                @Parameter(description = "User ID", required = true)
                @PathParam("userId") Long userId) {
                authService.logoutFromAllDevices(userId);
                ApiResponse<Object> response = ApiResponse.success("Logged out from all devices", null);
                return Response.ok(response).build();
        }

        /**
         * Refresh token endpoint
         */
        @POST
        @Path("/refresh")
        @Operation(summary = "Refresh access token", description = "Get a new access token using a valid refresh token")
        @APIResponses(value = {
                @APIResponse(responseCode = "200", description = "Token refreshed successfully"),
                @APIResponse(responseCode = "400", description = "Refresh token is required"),
                @APIResponse(responseCode = "401", description = "Invalid or expired refresh token")
        })
        public Response refreshToken(
                @RequestBody(description = "Refresh token", required = true,
                        content = @Content(schema = @Schema(implementation = RefreshTokenRequestDto.class)))
                RefreshTokenRequestDto refreshRequest) {
                if (refreshRequest == null || refreshRequest.refreshToken() == null || refreshRequest.refreshToken().trim().isEmpty()) {
                        ApiResponse<Object> response = ApiResponse.error(400, "Refresh token is required");
                        return Response.status(400).entity(response).build();
                }

                LoginResponseDto loginResponse = authService.refreshToken(refreshRequest.refreshToken());
                ApiResponse<LoginResponseDto> response = ApiResponse.success("Token refreshed successfully", loginResponse);
                return Response.ok(response).build();
        }

        /**
         * Set user status endpoint (for now can be done by anybody)
         */
        @PUT
        @Path("/users/{userId}/status")
        @Operation(summary = "Update user status", description = "Update the online/offline status of a user")
        @APIResponses(value = {
                @APIResponse(responseCode = "200", description = "User status updated successfully"),
                @APIResponse(responseCode = "404", description = "User not found")
        })
        public Response setUserStatus(
                @Parameter(description = "User ID", required = true)
                @PathParam("userId") Long userId,
                @RequestBody(description = "New status", required = true,
                        content = @Content(schema = @Schema(implementation = UpdateStatusRequestDto.class)))
                UpdateStatusRequestDto statusRequest) {
                // Update user status
                UserDto updatedUser = userService.updateUserStatus(userId, statusRequest.status());
                ApiResponse<UserDto> response = ApiResponse.success("User status updated successfully", updatedUser);
                return Response.ok(response).build();
        }
}