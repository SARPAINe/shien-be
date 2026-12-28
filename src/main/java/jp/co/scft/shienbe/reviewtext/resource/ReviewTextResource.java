package jp.co.scft.shienbe.reviewtext.resource;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jp.co.scft.shienbe.common.exception.ValidationException;
import jp.co.scft.shienbe.common.response.ApiResponse;
import jp.co.scft.shienbe.reviewtext.config.ReviewTextConfig;
import jp.co.scft.shienbe.reviewtext.dto.FilterReviewTextRequest;
import jp.co.scft.shienbe.reviewtext.dto.FilterReviewTextResponse;
import jp.co.scft.shienbe.reviewtext.dto.ReviewTextListRequest;
import jp.co.scft.shienbe.reviewtext.dto.ReviewTextListResponse;
import jp.co.scft.shienbe.reviewtext.dto.ReviewTextRegisterRequest;
import jp.co.scft.shienbe.reviewtext.dto.ReviewTextRegisterResponse;
import jp.co.scft.shienbe.reviewtext.dto.ReviewStatsResponse;
import jp.co.scft.shienbe.reviewtext.dto.UpdateStatusRequest;
import jp.co.scft.shienbe.reviewtext.dto.UpdateStatusResponse;
import jp.co.scft.shienbe.reviewtext.service.ReviewTextServiceInterface;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.parameters.RequestBody;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.List;

@Path("/api/v1/review-texts")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Review Texts", description = "Review text management operations for language learning")
public class ReviewTextResource {

    @Inject
    ReviewTextServiceInterface reviewTextService;

    @Inject
    ContainerRequestContext requestContext;

    @Inject
    ReviewTextConfig reviewTextConfig;

    @POST
    @Operation(summary = "Register review text", description = "Register a new text for review from a chat message")
    @APIResponses(value = {
            @APIResponse(responseCode = "201", description = "Text registered for review successfully"),
            @APIResponse(responseCode = "400", description = "Invalid input, maximum review text limit reached"),
            @APIResponse(responseCode = "404", description = "Message not found or user not found")
    })
    public Response registerReviewText(
            @RequestBody(description = "Review text registration data", required = true,
                    content = @Content(schema = @Schema(implementation = ReviewTextRegisterRequest.class)))
            ReviewTextRegisterRequest request) {
        // Validate request body
        if (request == null) {
            throw new ValidationException("Request body cannot be null");
        }
        
        Long userId = (Long) requestContext.getProperty("user_id");
        ReviewTextRegisterResponse response = reviewTextService.registerReviewText(request, userId);
        ApiResponse<ReviewTextRegisterResponse> apiResponse = ApiResponse.success(
                201, 
                "Text registered for review successfully", 
                response
        );
        return Response.status(Response.Status.CREATED).entity(apiResponse).build();
    }

    @GET
    @Operation(summary = "Get review texts list", description = "Retrieve paginated list of review texts with optional status filtering")
    @APIResponses(value = {
            @APIResponse(responseCode = "200", description = "Review texts retrieved successfully"),
            @APIResponse(responseCode = "400", description = "Invalid pagination or status parameters")
    })
    public Response getReviewTextsList(
            @Parameter(description = "Maximum number of review texts to return")
            @QueryParam("limit") Integer limit,
            @Parameter(description = "Number of review texts to skip")
            @QueryParam("offset") Integer offset,
            @Parameter(description = "Filter by status: 'memorized', 'unmemorized', or omit for mixed results")
            @QueryParam("status") String status) {
        Long userId = (Long) requestContext.getProperty("user_id");
        
        // Delegate validation and logic to service layer
        List<ReviewTextListResponse> reviewTexts = reviewTextService.getReviewTextsList(userId, limit, offset, status);
        ApiResponse<List<ReviewTextListResponse>> apiResponse = ApiResponse.success(
                "Review texts retrieved successfully", 
                reviewTexts
        );
        return Response.ok(apiResponse).build();
    }

    @POST
    @Path("/update-status")
    @Operation(summary = "Update review text status", description = "Update the memorization status of a review text")
    @APIResponses(value = {
            @APIResponse(responseCode = "200", description = "Review status updated successfully"),
            @APIResponse(responseCode = "400", description = "Invalid request or status already set"),
            @APIResponse(responseCode = "404", description = "Review text not found")
    })
    public Response updateStatus(
            @RequestBody(description = "Status update data", required = true,
                    content = @Content(schema = @Schema(implementation = UpdateStatusRequest.class)))
            UpdateStatusRequest request) {
        // Validate request body
        if (request == null) {
            throw new ValidationException("Request body cannot be null");
        }
        
        Long userId = (Long) requestContext.getProperty("user_id");
        UpdateStatusResponse response = reviewTextService.updateStatus(request, userId);
        ApiResponse<UpdateStatusResponse> apiResponse = ApiResponse.success(
                "Review status updated successfully", 
                response
        );
        return Response.ok(apiResponse).build();
    }

    @GET
    @Path("/stats")
    @Operation(summary = "Get review statistics", description = "Retrieve user's review text statistics including counts and memorization percentage")
    @APIResponses(value = {
            @APIResponse(responseCode = "200", description = "Review statistics retrieved successfully"),
            @APIResponse(responseCode = "404", description = "User not found")
    })
    public Response getReviewStats() {
        Long userId = (Long) requestContext.getProperty("user_id");
        ReviewStatsResponse response = reviewTextService.getReviewStats(userId);
        ApiResponse<ReviewStatsResponse> apiResponse = ApiResponse.success(
                "Review statistics retrieved successfully", 
                response
        );
        return Response.ok(apiResponse).build();
    }

    @POST
    @Path("/filter")
    @Operation(summary = "Filter review texts", description = "Filter review texts by display sequence and memorization group with navigation support")
    @APIResponses(value = {
            @APIResponse(responseCode = "200", description = "Review texts filtered successfully"),
            @APIResponse(responseCode = "400", description = "Invalid filter parameters"),
            @APIResponse(responseCode = "404", description = "User not found")
    })
    public Response filterReviewTexts(
            @RequestBody(description = "Filter criteria", required = true,
                    content = @Content(schema = @Schema(implementation = FilterReviewTextRequest.class)))
            FilterReviewTextRequest request) {
        // Validate request body
        if (request == null) {
            throw new ValidationException("Request body cannot be null");
        }
        
        Long userId = (Long) requestContext.getProperty("user_id");
        FilterReviewTextResponse response = reviewTextService.filterReviewTexts(request, userId);
        ApiResponse<List<ReviewTextListResponse>> apiResponse = ApiResponse.success(
                "Review texts filtered successfully", 
                response.data()
        );
        return Response.ok(apiResponse).build();
    }
}
