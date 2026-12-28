package jp.co.scft.shienbe.canned.resource;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jp.co.scft.shienbe.canned.dto.*;
import jp.co.scft.shienbe.canned.service.CannedServiceInterface;
import jp.co.scft.shienbe.common.response.ApiResponse;
import jp.co.scft.shienbe.common.exception.ValidationException;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.RequestBody;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.List;

@Path("/api/v1/canned-messages")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Canned Messages", description = "Pre-defined message templates management")
public class CannedResource {
    @Inject
    CannedServiceInterface cannedService;

    @Inject
    ContainerRequestContext requestContext;

    @POST
    @Operation(summary = "Create canned message", description = "Create a new canned message template")
    @APIResponses(value = {
            @APIResponse(responseCode = "201", description = "Canned message created successfully"),
            @APIResponse(responseCode = "400", description = "Invalid input")
    })
    public Response createCannedMessage(
            @RequestBody(description = "Canned message data",
                    content = @Content(schema = @Schema(implementation = CannedCreateRequest.class)))
            CannedCreateRequest cannedCreateRequest) {
        // Validate request body
        if (cannedCreateRequest == null) {
            throw new ValidationException("Request body is required");
        }
        
        // Validate japaneseText
        if (cannedCreateRequest.japaneseText() == null || cannedCreateRequest.japaneseText().trim().isEmpty()) {
            throw new ValidationException("Japanese text is required and cannot be empty");
        }
        
        Long userId = (Long) requestContext.getProperty("user_id");
        
        CannedCreateResponse cannedCreateResponse = cannedService.createCannedMessage(cannedCreateRequest, userId);
        
        ApiResponse<CannedCreateResponse> response = ApiResponse.success(
                201,
                "Canned message created successfully",
                cannedCreateResponse
        );
        
        return Response.status(Response.Status.CREATED).entity(response).build();
    }

    @GET
    @Operation(summary = "Get all canned messages", description = "Retrieve all canned messages for the authenticated user")
    @APIResponses(value = {
            @APIResponse(responseCode = "200", description = "Canned messages retrieved successfully")
    })
    public Response getAllCannedMessages() {
        Long userId = (Long) requestContext.getProperty("user_id");

        List<CannedMessageDto> cannedMessages = cannedService.getAllCannedMessages(userId);

        ApiResponse<List<CannedMessageDto>> response = ApiResponse.success(
                "Canned messages retrieved successfully",
                cannedMessages
        );

        return Response.ok(response).build();
    }

    @POST
    @Path("/delete")
    @Operation(summary = "Delete canned message", description = "Delete a canned message by ID")
    @APIResponses(value = {
            @APIResponse(responseCode = "200", description = "Canned message deleted successfully"),
            @APIResponse(responseCode = "404", description = "Canned message not found")
    })
    public Response deleteCannedMessage(
            @RequestBody(description = "Canned message ID to delete",
                    content = @Content(schema = @Schema(implementation = CannedDeleteRequest.class)))
            CannedDeleteRequest cannedDeleteRequest) {
        // Validate request body
        if (cannedDeleteRequest == null) {
            throw new ValidationException("Request body is required");
        }
        
        // Validate cannedId
        if (cannedDeleteRequest.cannedId() == null) {
            throw new ValidationException("Canned ID is required");
        }
        
        Long userId = (Long) requestContext.getProperty("user_id");

        CannedDeleteResponse cannedDeleteResponse = cannedService.deleteCannedMessage(
                cannedDeleteRequest.cannedId(),
                userId
        );

        ApiResponse<CannedDeleteResponse> response = ApiResponse.success(
                "Canned message deleted successfully",
                cannedDeleteResponse
        );

        return Response.ok(response).build();
    }

    @POST
    @Path("/reorder")
    @Operation(summary = "Reorder canned messages", description = "Update the display order of canned messages")
    @APIResponses(value = {
            @APIResponse(responseCode = "200", description = "Canned messages reordered successfully"),
            @APIResponse(responseCode = "400", description = "Invalid input")
    })
    public Response reorderCannedMessages(
            @RequestBody(description = "New order of canned message IDs",
                    content = @Content(schema = @Schema(implementation = CannedReorderRequest.class)))
            CannedReorderRequest cannedReorderRequest) {
        // Validate request body
        if (cannedReorderRequest == null) {
            throw new ValidationException("Request body is required");
        }
        
        // Validate cannedIds
        if (cannedReorderRequest.cannedIds() == null || cannedReorderRequest.cannedIds().isEmpty()) {
            throw new ValidationException("Canned IDs list is required and cannot be empty");
        }
        
        Long userId = (Long) requestContext.getProperty("user_id");

        CannedReorderResponse cannedReorderResponse = cannedService.reorderCannedMessages(
                cannedReorderRequest,
                userId
        );

        ApiResponse<CannedReorderResponse> response = ApiResponse.success(
                "Canned messages reordered successfully",
                cannedReorderResponse
        );

        return Response.ok(response).build();
    }

    @POST
    @Path("/recent")
    @Operation(summary = "Add recent canned message", description = "Mark a canned message as recently used")
    @APIResponses(value = {
            @APIResponse(responseCode = "201", description = "Recent canned message added successfully"),
            @APIResponse(responseCode = "400", description = "Invalid input")
    })
    public Response addRecentCannedMessage(
            @RequestBody(description = "Recent canned message data",
                    content = @Content(schema = @Schema(implementation = RecentCannedRequest.class)))
            RecentCannedRequest recentCannedRequest) {
        // Validate request body
        if (recentCannedRequest == null) {
            throw new ValidationException("Request body is required");
        }
        
        // Validate cannedId
        if (recentCannedRequest.cannedId() == null) {
            throw new ValidationException("Canned ID is required");
        }
        
        // Validate isSystem flag
        if (recentCannedRequest.isSystem() == null) {
            throw new ValidationException("isSystem flag is required");
        }
        
        Long userId = (Long) requestContext.getProperty("user_id");

        cannedService.addRecentCannedMessage(recentCannedRequest, userId);

        ApiResponse<Void> response = ApiResponse.success(
                201,
                "Recent canned message added successfully",
                null
        );

        return Response.status(Response.Status.CREATED).entity(response).build();
    }

    @GET
    @Path("/recent")
    @Operation(summary = "Get recent canned messages", description = "Retrieve recently used canned messages for the authenticated user")
    @APIResponses(value = {
            @APIResponse(responseCode = "200", description = "Recent canned messages retrieved successfully")
    })
    public Response getRecentCannedMessages() {
        Long userId = (Long) requestContext.getProperty("user_id");

        List<RecentCannedResponse> recentMessages = cannedService.getRecentCannedMessages(userId);

        ApiResponse<List<RecentCannedResponse>> response = ApiResponse.success(
                "Recent canned messages retrieved successfully",
                recentMessages
        );

        return Response.ok(response).build();
    }
}
