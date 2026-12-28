package jp.co.scft.shienbe.room.resource;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jp.co.scft.shienbe.common.response.ApiResponse;
import jp.co.scft.shienbe.room.dto.*;
import jp.co.scft.shienbe.room.service.RoomServiceInterface;
import jp.co.scft.shienbe.room.service.RoomEventServiceInterface;
import jp.co.scft.shienbe.user.dto.UserDto;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.parameters.RequestBody;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.List;

@Path("/api/v1/rooms")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Rooms", description = "Chat room management operations")
public class RoomResource {

    @Inject
    RoomServiceInterface roomService;

    @Inject
    RoomEventServiceInterface roomEventService;

    @Inject
    ContainerRequestContext requestContext;


    @ConfigProperty(name = "room.default-limit", defaultValue = "20")
    int defaultLimit;

    @ConfigProperty(name = "room.default-offset", defaultValue = "0")
    int defaultOffset;

    @ConfigProperty(name = "room.max-limit", defaultValue = "100")
    int maxLimit;

    @ConfigProperty(name = "room.name-max-length", defaultValue = "100")
    Long roomNameMaxLength;


    @GET
    @Operation(summary = "Get user's rooms", description = "Retrieve all rooms for the authenticated user with pagination")
    @APIResponses(value = {
            @APIResponse(responseCode = "200", description = "Rooms retrieved successfully"),
            @APIResponse(responseCode = "400", description = "Invalid pagination parameters")
    })
    public Response getAllRoomsByUserId(
            @Parameter(description = "Maximum number of rooms to return")
            @QueryParam("limit") Integer limit,
            @Parameter(description = "Number of rooms to skip")
            @QueryParam("offset") Integer offset) {

        if (limit == null) limit = defaultLimit;
        if (offset == null) offset = defaultOffset;
        if (limit > maxLimit) limit = maxLimit;

        if (limit < 0 || offset < 0) {
            ApiResponse<?> error = ApiResponse.error(404, "Limit and offset must be non-negative");
            return Response.status(Response.Status.BAD_REQUEST).entity(error).build();
        }

        Long userId = (Long) requestContext.getProperty("user_id");
        List<RoomDto> roomDtos = roomService.getAllRoomsByUserId(limit, offset, userId);
        ApiResponse<List<RoomDto>> response = ApiResponse.success("Rooms retrieved successfully", roomDtos);
        return Response.ok(response).build();
    }

    @POST
    @Operation(summary = "Create room", description = "Create a new chat room")
    @APIResponses(value = {
            @APIResponse(responseCode = "200", description = "Room created successfully"),
            @APIResponse(responseCode = "400", description = "Invalid input")
    })
    public Response createRoom(
            @RequestBody(description = "Room creation data",
                    content = @Content(schema = @Schema(implementation = RoomCreateRequest.class)))
            RoomCreateRequest roomCreateRequest) {
        Long userId = (Long) requestContext.getProperty("user_id");
        RoomCreateResponse roomCreateResponse = roomService.createRoom(roomCreateRequest, userId, roomNameMaxLength);
        ApiResponse<RoomCreateResponse> response = ApiResponse.success(roomCreateResponse);
        return Response.ok(response).build();
    }

    @GET
    @Path("/{roomId}")
    @Operation(summary = "Get room details", description = "Retrieve detailed information about a specific room")
    @APIResponses(value = {
            @APIResponse(responseCode = "200", description = "Room details retrieved successfully"),
            @APIResponse(responseCode = "404", description = "Room not found")
    })
    public Response getRoomById(
            @Parameter(description = "Room ID", required = true)
            @PathParam("roomId") Long roomId) {
        Long userId = (Long) requestContext.getProperty("user_id");
        RoomDetailsRequest roomDetailsRequest = new RoomDetailsRequest(roomId);
        RoomDetailsResponse roomDetailsResponse = roomService.getRoomById(roomDetailsRequest, userId);
        ApiResponse<RoomDetailsResponse> response = ApiResponse.success("Room details retrieved successfully", roomDetailsResponse);
        return Response.ok(response).build();
    }

    @POST
    @Path("/details")
    @Operation(summary = "Get room details", description = "Retrieve detailed information about a specific room")
    @APIResponses(value = {
            @APIResponse(responseCode = "200", description = "Room details retrieved successfully"),
            @APIResponse(responseCode = "404", description = "Room not found")
    })
    public Response getRoomById(
            @RequestBody(description = "Room ID request",
                    content = @Content(schema = @Schema(implementation = RoomDetailsRequest.class)))
            RoomDetailsRequest roomDetailsRequest) {
        Long userId = (Long) requestContext.getProperty("user_id");
        RoomDetailsResponse roomDetailsResponse = roomService.getRoomById(roomDetailsRequest, userId);
        ApiResponse<RoomDetailsResponse> response = ApiResponse.success("Room details retrieved successfully", roomDetailsResponse);
        return Response.ok(response).build();
    }

    @POST
    @Path("/add")
    @Operation(summary = "Add room members", description = "Add new members to an existing room")
    @APIResponses(value = {
            @APIResponse(responseCode = "200", description = "Members added successfully"),
            @APIResponse(responseCode = "404", description = "Room not found")
    })
    public Response addRoomMembers(
            @RequestBody(description = "Members to add",
                    content = @Content(schema = @Schema(implementation = RoomAddMembersRequest.class)))
            RoomAddMembersRequest roomAddMemberRequest) {
        Long userId = (Long) requestContext.getProperty("user_id");
        RoomAddMembersResponse roomAddMemberResponse = roomService.addRoomMembers(roomAddMemberRequest, userId);

        ApiResponse<RoomAddMembersResponse> response = ApiResponse.success("Members added successfully", roomAddMemberResponse);
        return Response.ok(response).build();
    }

    @PUT
    @Path("/{roomId}")
    @Operation(summary = "Update room", description = "Update room information")
    @APIResponses(value = {
            @APIResponse(responseCode = "200", description = "Room updated successfully"),
            @APIResponse(responseCode = "404", description = "Room not found")
    })
    public Response updateRoom(
            @Parameter(description = "Room ID", required = true)
            @PathParam("roomId") Long roomId,
            @RequestBody(description = "Room update data",
                    content = @Content(schema = @Schema(implementation = RoomUpdateRequest.class)))
            RoomUpdateRequest roomUpdateRequest) {
        Long userId = (Long) requestContext.getProperty("user_id");
        RoomUpdateResponse roomUpdateResponse = roomService.updateRoom(roomId, roomUpdateRequest, userId, roomNameMaxLength);
        ApiResponse<RoomUpdateResponse> response = ApiResponse.success("Room updated successfully", roomUpdateResponse);
        return Response.ok(response).build();
    }

    @POST
    @Path("/leave")
    @Operation(summary = "Leave room", description = "Remove the authenticated user from a room")
    @APIResponses(value = {
            @APIResponse(responseCode = "200", description = "User left the room successfully"),
            @APIResponse(responseCode = "404", description = "Room not found")
    })
    public Response leaveRoom(
            @RequestBody(description = "Room leave request",
                    content = @Content(schema = @Schema(implementation = RoomLeaveRequest.class)))
            RoomLeaveRequest roomLeaveRequest) {
        Long userId = (Long) requestContext.getProperty("user_id");
        RoomLeaveResponse roomLeaveResponse = roomService.leaveRoom(roomLeaveRequest, userId);
        ApiResponse<RoomLeaveResponse> response = ApiResponse.success("User left the room successfully", roomLeaveResponse);
        return Response.ok(response).build();
    }

    @GET
    @Path("/members")
    @Operation(summary = "Get candidate users for room creation",
            description = "Retrieve list of users that can be added when creating a new room")
    @APIResponses(value = {
            @APIResponse(responseCode = "200", description = "Candidate users retrieved successfully")
    })
    public Response getCreateRoomCandidateUsers() {
        Long userId = (Long) requestContext.getProperty("user_id");
        List<UserDto> userDtos = roomService.getCreateRoomCandidateUsers(userId);
        ApiResponse<List<UserDto>> response = ApiResponse.success(userDtos);
        return Response.ok(response).build();
    }

    @GET
    @Path("/members/{roomId}")
    @Operation(summary = "Get room members", description = "Retrieve all members of a specific room")
    @APIResponses(value = {
            @APIResponse(responseCode = "200", description = "Room members retrieved successfully"),
            @APIResponse(responseCode = "404", description = "Room not found")
    })
    public Response getRoomMembers(
            @Parameter(description = "Room ID", required = true)
            @PathParam("roomId") Long roomId) {
        Long userId = (Long) requestContext.getProperty("user_id");
        List<RoomMemberResponse> roomMembers = roomService.getRoomMembers(roomId, userId);
        ApiResponse<List<RoomMemberResponse>> response = ApiResponse.success("Room member list retrieved sucessfully", roomMembers);
        return Response.ok(response).build();
    }

    @GET
    @Path("/candidate-members/{roomId}")
    @Operation(summary = "Get candidate members",
            description = "Retrieve list of users that can be added to an existing room")
    @APIResponses(value = {
            @APIResponse(responseCode = "200", description = "Candidate members retrieved successfully"),
            @APIResponse(responseCode = "404", description = "Room not found")
    })
    public Response getCandidateMembers(
            @Parameter(description = "Room ID", required = true)
            @PathParam("roomId") Long roomId) {
        Long userId = (Long) requestContext.getProperty("user_id");
        List<RoomMemberResponse> candidateMembers = roomService.getCandidateMembers(roomId, userId);
        ApiResponse<List<RoomMemberResponse>> response = ApiResponse.success("Candidate member list retrieved successfully", candidateMembers);
        return Response.ok(response).build();
    }

    @GET
    @Path("/{roomId}/events")
    @Operation(summary = "Get room events",
            description = "Retrieve room system events (user added/left) within a message ID range")
    @APIResponses(value = {
            @APIResponse(responseCode = "200", description = "Room events retrieved successfully"),
            @APIResponse(responseCode = "400", description = "Invalid parameters"),
            @APIResponse(responseCode = "404", description = "Room not found")
    })
    public Response getRoomEvents(
            @Parameter(description = "Room ID", required = true)
            @PathParam("roomId") Long roomId,
            @Parameter(description = "Minimum message ID", required = true)
            @QueryParam("min") Long minMessageId,
            @Parameter(description = "Maximum message ID", required = true)
            @QueryParam("max") Long maxMessageId) {

        if (minMessageId == null || maxMessageId == null) {
            ApiResponse<?> error = ApiResponse.error(400, "Both min and max message IDs are required");
            return Response.status(Response.Status.BAD_REQUEST).entity(error).build();
        }

        if (minMessageId < 0 || maxMessageId < 0) {
            ApiResponse<?> error = ApiResponse.error(400, "Message IDs must be non-negative");
            return Response.status(Response.Status.BAD_REQUEST).entity(error).build();
        }

        if (minMessageId > maxMessageId) {
            ApiResponse<?> error = ApiResponse.error(400, "Min message ID cannot be greater than max message ID");
            return Response.status(Response.Status.BAD_REQUEST).entity(error).build();
        }

        Long userId = (Long) requestContext.getProperty("user_id");
        List<RoomEventDto> events = roomEventService.findEventsByMessageRange(roomId, minMessageId, maxMessageId, userId);
        RoomEventsResponse response = RoomEventsResponse.from(roomId, minMessageId, maxMessageId, events);
        ApiResponse<RoomEventsResponse> apiResponse = ApiResponse.success("Room events retrieved successfully", response);
        return Response.ok(apiResponse).build();
    }
}
