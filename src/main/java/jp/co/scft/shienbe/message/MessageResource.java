package jp.co.scft.shienbe.message;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jp.co.scft.shienbe.common.exception.ResourceNotFoundException;
import jp.co.scft.shienbe.common.exception.ValidationException;
import jp.co.scft.shienbe.common.response.ApiResponse;
import jp.co.scft.shienbe.message.dto.*;
import jp.co.scft.shienbe.message.service.MessageServiceInterface;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.parameters.RequestBody;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.List;

@Path("/api/v1/messages")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Messages", description = "Message management and translation operations")
public class MessageResource {

    @Inject
    MessageServiceInterface messageService;

    @Inject
    ContainerRequestContext requestContext;

    /**
     * Get messages for a specific room with pagination
     * GET /api/v1/messages/room/{roomId}?limit=50&offset=0
     *
     * Note: Message creation happens via WebSocket (CHAT_MESSAGE event), not REST API
     */
    @GET
    @Path("/room/{roomId}")
    @Operation(summary = "Get room messages", description = "Retrieve messages for a specific room with pagination")
    @APIResponses(value = {
            @APIResponse(responseCode = "200", description = "Messages retrieved successfully"),
            @APIResponse(responseCode = "404", description = "Room not found")
    })
    public Response getMessagesByRoomId(
            @Parameter(description = "Room ID", required = true)
            @PathParam("roomId") Long roomId,
            @Parameter(description = "Maximum number of messages to return")
            @QueryParam("limit") @DefaultValue("50") int limit,
            @Parameter(description = "Number of messages to skip")
            @QueryParam("offset") @DefaultValue("0") int offset) {

        Long userId = (Long) requestContext.getProperty("user_id");
        List<MessageDto> messages = messageService.getMessagesByRoomId(roomId, limit, offset, userId);
        ApiResponse<List<MessageDto>> response = ApiResponse.success(messages);
        return Response.ok(response).build();
    }

    /**
     * Delete a message (soft delete)
     * POST /api/v1/messages/delete
     *
     * Only the sender of the message can delete it
     */
    @POST
    @Path("/delete")
    @Consumes(MediaType.APPLICATION_JSON)
    @Operation(summary = "Delete message", description = "Soft delete a message (only sender can delete)")
    @APIResponses(value = {
            @APIResponse(responseCode = "200", description = "Message deleted successfully"),
            @APIResponse(responseCode = "403", description = "Forbidden - Not the message sender"),
            @APIResponse(responseCode = "404", description = "Message not found")
    })
    @RequestBody(description = "Delete message request body", required = true,
        content = @Content(schema = @Schema(implementation = MessageDeleteRequest.class)))
    public Response deleteMessage(MessageDeleteRequest request) {
        Long userId = (Long) requestContext.getProperty("user_id");
        MessageDeleteResponse deleteResponse = messageService.deleteMessage(request.getMessageId(), userId);
        ApiResponse<MessageDeleteResponse> response = ApiResponse.success(deleteResponse);
        return Response.ok(response).build();
    }

    /**
     * Create or update message translation
     * PUT /api/v1/messages/{messageId}/translation
     *
     * All language fields are optional - only provide the languages you want to update
     *
     * Example request body:
     * {
     *   "japaneseText": "こんにちは",
     *   "vietnameseText": "Xin chào"
     * }
     */
    @POST
    @Path("/{messageId}/translation")
    @Consumes(MediaType.APPLICATION_JSON)
    @Operation(summary = "Create or update translation", description = "Create or update message translation for multiple languages")
    @APIResponses(value = {
            @APIResponse(responseCode = "200", description = "Translation created/updated successfully"),
            @APIResponse(responseCode = "404", description = "Message not found")
    })
    public Response createOrUpdateTranslation(
            @Parameter(description = "Message ID", required = true)
            @PathParam("messageId") Long messageId,
            @RequestBody(description = "Translation data", required = true,
                    content = @Content(schema = @Schema(implementation = MessageTranslationRequest.class)))
            MessageTranslationRequest request) {

        MessageTranslationDto translation = messageService.createOrUpdateTranslation(messageId, request);
        ApiResponse<MessageTranslationDto> response = ApiResponse.success(
            "Translation created/updated successfully", translation);
        return Response.ok(response).build();
    }

    /**
     * Get message translation
     * GET /api/v1/messages/{messageId}/translation
     *
     * Returns all available translations for the message
     */
    @GET
    @Path("/{messageId}/translation")
    @Operation(summary = "Get message translation", description = "Retrieve all available translations for a message")
    @APIResponses(value = {
            @APIResponse(responseCode = "200", description = "Translation retrieved successfully"),
            @APIResponse(responseCode = "404", description = "Translation not found")
    })
    public Response getTranslation(
            @Parameter(description = "Message ID", required = true)
            @PathParam("messageId") Long messageId) {
        MessageTranslationDto translation = messageService.getTranslation(messageId);

        if (translation == null) {
            throw new ResourceNotFoundException("Translation not found for message ID: " + messageId);
        }

        ApiResponse<MessageTranslationDto> response = ApiResponse.success(translation);
        return Response.ok(response).build();
    }

    /**
     * Mark messages as read in a room
     * PUT /api/v1/messages/mark-read
     */
    @PUT
    @Path("/mark-read")
    @Operation(summary = "Mark message as read", description = "Mark a message as read for the current user")
    @APIResponses(value = {
        @APIResponse(
            responseCode = "200",
            description = "Message marked as read successfully",
            content = @Content(schema = @Schema(implementation = MessageMarkReadResponse.class))
        ),
        @APIResponse(responseCode = "400", description = "Invalid request body or validation error"),
        @APIResponse(responseCode = "403", description = "Forbidden - User is inactive or not allowed"),
        @APIResponse(responseCode = "404", description = "Message or room not found")
    })
    @RequestBody(description = "Mark message as read request body", required = true,
        content = @Content(schema = @Schema(implementation = MessageMarkReadRequest.class)))
    public Response markMessageAsRead(MessageMarkReadRequest messageMarkReadRequest) {
        Long userId = (Long) requestContext.getProperty("user_id");
        MessageMarkReadResponse messageMarkReadResponse = messageService.markMessageAsRead(messageMarkReadRequest, userId);
        ApiResponse<MessageMarkReadResponse> response = ApiResponse.success("Message marked as read successfully", messageMarkReadResponse);
        return Response.ok(response).build();
    }

    @GET
    @Path("/rooms/{roomId}/{messageRoomSeq}/viewers")
    @Operation(summary = "Get members with read status", description = "Retrieve members who have read the specified message")
    @APIResponses(value = {
        @APIResponse(
            responseCode = "200",
            description = "Members with read status received successfully",
            content = @Content(schema = @Schema(implementation = RoomMemberReadStatusResponse.class))
        ),
        @APIResponse(responseCode = "400", description = "Invalid room ID or message room sequence"),
        @APIResponse(responseCode = "403", description = "Forbidden - User is inactive or not allowed"),
        @APIResponse(responseCode = "404", description = "Room or message not found")
    })
    public Response getRoomMembersWithReadStatus(
            @Parameter(description = "Room ID", required = true)
            @PathParam("roomId") Long roomId,
            @Parameter(description = "Message ID", required = true)
            @PathParam("messageRoomSeq") Long messageRoomSeq) {
        if (roomId == null || roomId <= 0) {
            throw new ValidationException("Invalid room ID");
        }
        if (messageRoomSeq == null || messageRoomSeq <= 0) {
            throw new ValidationException("Invalid message room sequence");
        }
        Long userId = (Long) requestContext.getProperty("user_id");
        List<RoomMemberReadStatusResponse> roomMembersReadStatusResponse = messageService.getRoomMembersWithReadStatus(roomId, messageRoomSeq, userId);
        ApiResponse<List<RoomMemberReadStatusResponse>> response = ApiResponse.success("Members with read status received successfully", roomMembersReadStatusResponse);
        return Response.ok(response).build();
    }
}

