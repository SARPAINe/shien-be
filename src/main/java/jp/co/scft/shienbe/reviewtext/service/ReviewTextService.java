package jp.co.scft.shienbe.reviewtext.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jp.co.scft.shienbe.common.exception.ResourceNotFoundException;
import jp.co.scft.shienbe.common.exception.ValidationException;
import jp.co.scft.shienbe.common.validation.UserValidator;
import jp.co.scft.shienbe.message.dto.MessageDto;
import jp.co.scft.shienbe.message.repository.MessageRepositoryInterface;
import jp.co.scft.shienbe.reviewtext.config.ReviewTextConfig;
import jp.co.scft.shienbe.reviewtext.dto.ChatHistoryDto;
import jp.co.scft.shienbe.reviewtext.dto.FilterReviewTextRequest;
import jp.co.scft.shienbe.reviewtext.dto.FilterReviewTextResponse;
import jp.co.scft.shienbe.reviewtext.dto.ReviewTextListDto;
import jp.co.scft.shienbe.reviewtext.dto.ReviewTextListResponse;
import jp.co.scft.shienbe.reviewtext.dto.ReviewTextRegisterRequest;
import jp.co.scft.shienbe.reviewtext.dto.ReviewTextRegisterResponse;
import jp.co.scft.shienbe.reviewtext.dto.ReviewStatsDto;
import jp.co.scft.shienbe.reviewtext.dto.ReviewStatsResponse;
import jp.co.scft.shienbe.reviewtext.dto.UpdateStatusRequest;
import jp.co.scft.shienbe.reviewtext.dto.UpdateStatusResponse;
import jp.co.scft.shienbe.reviewtext.dto.ViewOriginalDto;
import jp.co.scft.shienbe.reviewtext.dto.ViewOriginalRequest;
import jp.co.scft.shienbe.reviewtext.dto.ViewOriginalResponse;
import jp.co.scft.shienbe.reviewtext.model.ReviewText;
import jp.co.scft.shienbe.reviewtext.repository.ReviewTextRepositoryInterface;

import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class ReviewTextService implements ReviewTextServiceInterface {

    @Inject
    ReviewTextRepositoryInterface reviewTextRepository;

    @Inject
    MessageRepositoryInterface messageRepository;

    @Inject
    UserValidator userValidator;

    @Inject
    ReviewTextConfig reviewTextConfig;

    @Override
    @Transactional
    public ReviewTextRegisterResponse registerReviewText(ReviewTextRegisterRequest request, Long userId) {
        // Validate user exists and is active
        userValidator.validateUsersExistOrActive(List.of(userId));

        // Check user's review text limit
        Long currentCount = reviewTextRepository.countByUserId(userId);
        if (currentCount >= reviewTextConfig.getMaxUserLimit()) {
            throw new ValidationException("Maximum review text limit reached.");
        }

        // Create new review text entity
        ReviewText reviewText = new ReviewText();
        reviewText.setMessageId(request.messageId());
        reviewText.setUserId(userId);
        reviewText.setReviewText(request.reviewText());
        reviewText.setStatus("unmemorized");

        // Save to database
        Long reviewId = reviewTextRepository.create(reviewText);

        // Fetch the created review text to get generated fields
        ReviewText savedReviewText = reviewTextRepository.findById(reviewId);

        // Return response
        return ReviewTextRegisterResponse.from(savedReviewText);
    }

    @Override
    public List<ReviewTextListResponse> getReviewTextsList(Long userId, Integer limit, Integer offset, String status) {
        // Validate user exists and is active
        userValidator.validateUsersExistOrActive(List.of(userId));

        // Validate status if provided
        if (status != null && !status.isEmpty()) {
            if (!status.equals("memorized") && !status.equals("unmemorized")) {
                throw new ValidationException("Invalid status value. Must be 'memorized' or 'unmemorized'");
            }
        }

        // When status is provided
        if (status != null && !status.isEmpty()) {
            // Use provided limit/offset or defaults
            int finalLimit = (limit != null) ? limit : reviewTextConfig.getDefaultLimit();
            int finalOffset = (offset != null) ? offset : reviewTextConfig.getDefaultOffset();
            
            // Validate parameters
            if (finalLimit < 0) {
                throw new ValidationException("Limit cannot be negative");
            }
            if (finalOffset < 0) {
                throw new ValidationException("Offset cannot be negative");
            }
            if (finalLimit > reviewTextConfig.getMaxLimit()) {
                throw new ValidationException("Limit cannot exceed " + reviewTextConfig.getMaxLimit());
            }
            
            // Fetch review texts filtered by status
            // Memorized: DESC order, Unmemorized: ASC order
            String sortOrder = status.equals("unmemorized") ? "ASC" : "DESC";
            List<ReviewTextListDto> dtos = reviewTextRepository.findByUserIdAndStatusWithPagination(userId, status, finalLimit, finalOffset, sortOrder);
            return convertToResponseList(dtos);
        }
        
        // When status is not provided - fetch 10 memorized + 10 unmemorized
        int memorizedLimit = reviewTextConfig.getMemorizedOrUnmemorizedLimit();
        int unmemorizedLimit = reviewTextConfig.getMemorizedOrUnmemorizedLimit();
        int defaultOffset = reviewTextConfig.getDefaultOffset();
        
        // Fetch memorized reviews (DESC order - most recently updated first)
        List<ReviewTextListDto> memorizedDtos = reviewTextRepository.findByUserIdAndStatusWithPagination(
                userId, "memorized", memorizedLimit, defaultOffset, "DESC");
        
        // Fetch unmemorized reviews (ASC order - oldest updated first)
        List<ReviewTextListDto> unmemorizedDtos = reviewTextRepository.findByUserIdAndStatusWithPagination(
                userId, "unmemorized", unmemorizedLimit, defaultOffset, "ASC");
        
        // Combine both lists
        List<ReviewTextListResponse> combinedList = new java.util.ArrayList<>();
        combinedList.addAll(convertToResponseList(memorizedDtos));
        combinedList.addAll(convertToResponseList(unmemorizedDtos));
        
        return combinedList;
    }

    private List<ReviewTextListResponse> convertToResponseList(List<ReviewTextListDto> dtos) {
        return dtos.stream()
                .map(dto -> {
                    // Calculate offset: lastRoomSeq - (roomSeq + (ROOM_MESSAGE_HISTORY_LIMIT/2))
                    // Ensure offset is not negative
                    Integer roomMessageHistoryLimit = reviewTextConfig.getRoomMessageHistoryLimit();
                    long calculatedOffset = dto.lastRoomSeq() - (dto.roomSeq() + (roomMessageHistoryLimit / 2));
                    long offset = Math.max(0, calculatedOffset);
                    
                    ChatHistoryDto chatHistory = new ChatHistoryDto(
                            dto.messageSenderId(),
                            dto.messageSenderName(),
                            dto.roomName(),
                            dto.messageCreatedAt(),
                            dto.roomId(),
                            dto.roomSeq(),
                            dto.messageId(),
                            offset
                    );
                    return new ReviewTextListResponse(
                            dto.reviewId(),
                            dto.status(),
                            dto.updatedAt(),
                            dto.reviewText(),
                            chatHistory
                    );
                })
                .toList();
    }

    @Override
    @Transactional
    public UpdateStatusResponse updateStatus(UpdateStatusRequest request, Long userId) {
        // Validate user exists and is active
        userValidator.validateUsersExistOrActive(List.of(userId));

        // Fetch review text to verify it exists and belongs to user
        ReviewText reviewText = reviewTextRepository.findById(request.reviewId());
        
        if (reviewText == null) {
            throw new ResourceNotFoundException("Review text not found with ID: " + request.reviewId());
        }

        // Verify that the review text belongs to the requesting user
        if (!reviewText.getUserId().equals(userId)) {
            throw new ResourceNotFoundException("Review text not found with ID: " + request.reviewId());
        }

        // Check if status is already set to the requested value
        if (reviewText.getStatus().equals(request.status())) {
            throw new ValidationException("Review text status is already set to " + request.status());
        }

        // Update the status
        int updatedRows = reviewTextRepository.updateStatus(request.reviewId(), request.status());
        
        if (updatedRows == 0) {
            throw new ResourceNotFoundException("Failed to update review text status");
        }

        // Fetch the updated review text to get the new updatedAt timestamp
        ReviewText updatedReviewText = reviewTextRepository.findById(request.reviewId());


        // Return response with updatedAt
        return new UpdateStatusResponse(request.reviewId(), request.status(), updatedReviewText.getUpdatedAt());
    }

    @Override
    public ViewOriginalResponse viewOriginalMessage(ViewOriginalRequest request, Long userId) {
        // Validate user exists and is active
        userValidator.validateUsersExistOrActive(List.of(userId));

        // Fetch review text to verify it exists and belongs to user
        ReviewText reviewText = reviewTextRepository.findById(request.reviewId());
        
        if (reviewText == null) {
            throw new ResourceNotFoundException("Review text not found with ID: " + request.reviewId());
        }

        // Verify that the review text belongs to the requesting user
        if (!reviewText.getUserId().equals(userId)) {
            throw new ResourceNotFoundException("Review text not found with ID: " + request.reviewId());
        }

        // Fetch original message details
        ViewOriginalDto originalMessageDto = reviewTextRepository.findOriginalMessageByReviewId(request.reviewId());
        
        if (originalMessageDto == null) {
            throw new ResourceNotFoundException("Original message not found for review ID: " + request.reviewId());
        }

        // Calculate offset: last room sequence - (room sequence + (ROOM_MESSAGE_HISTORY_LIMIT/2))
        // Ensure offset is not negative
        Integer roomMessageHistoryLimit = reviewTextConfig.getRoomMessageHistoryLimit();
        long calculatedOffset = originalMessageDto.lastRoomSeq() - (originalMessageDto.roomSeq() + (roomMessageHistoryLimit / 2));
        long offset = Math.max(0, calculatedOffset);

        // Create response with calculated offset
        ViewOriginalResponse response = new ViewOriginalResponse(
                originalMessageDto.roomId(),
                originalMessageDto.roomSeq(),
                originalMessageDto.messageId(),
                offset
        );

        return response;
    }

    @Override
    public ReviewStatsResponse getReviewStats(Long userId) {
        // Validate user exists and is active
        userValidator.validateUsersExistOrActive(List.of(userId));

        // Fetch statistics from repository
        ReviewStatsDto statsDto = reviewTextRepository.getStatsByUserId(userId);
        
        // Handle null values - default to 0
        Long totalReviews = statsDto.totalReviews() != null ? statsDto.totalReviews() : 0L;
        Long memorizedCount = statsDto.memorizedCount() != null ? statsDto.memorizedCount() : 0L;
        Long unmemorizedCount = statsDto.unmemorizedCount() != null ? statsDto.unmemorizedCount() : 0L;
        LocalDateTime latestReviewDate = statsDto.latestReviewDate() != null ? statsDto.latestReviewDate() : null;
        
        // Calculate memorization percentage as whole number (rounded)
        Long memorizedPercentage = 0L;
        if (totalReviews > 0) {
            double percentage = (memorizedCount.doubleValue() / totalReviews.doubleValue()) * 100;
            memorizedPercentage = Math.round(percentage);
        }
        
        // Return response with calculated percentage
        return new ReviewStatsResponse(
                totalReviews,
                memorizedCount,
                unmemorizedCount,
                memorizedPercentage,
                latestReviewDate
        );
    }

    @Override
    public FilterReviewTextResponse filterReviewTexts(FilterReviewTextRequest request, Long userId) {
        // Validate user exists and is active
        userValidator.validateUsersExistOrActive(List.of(userId));

        // Fetch filtered review IDs from repository
        List<Long> reviewIds = reviewTextRepository.filterReviewIds(userId, request.displaySequence(), request.group());

        // If no review IDs found, return empty list
        if (reviewIds == null || reviewIds.isEmpty()) {
            return new FilterReviewTextResponse(List.of());
        }

        // Fetch full review details by IDs
        List<ReviewTextListDto> reviewDtos = reviewTextRepository.findByReviewIds(reviewIds);

        // Convert to response list with chat history and offset calculation
        List<ReviewTextListResponse> reviewTexts = convertToResponseList(reviewDtos);

        // Return response
        return new FilterReviewTextResponse(reviewTexts);
    }
}
