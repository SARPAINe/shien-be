package jp.co.scft.shienbe.reviewtext.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jp.co.scft.shienbe.reviewtext.dto.ReviewStatsDto;
import jp.co.scft.shienbe.reviewtext.dto.ReviewTextListDto;
import jp.co.scft.shienbe.reviewtext.dto.ReviewTextListResponse;
import jp.co.scft.shienbe.reviewtext.dto.ViewOriginalDto;
import jp.co.scft.shienbe.reviewtext.dto.ViewOriginalResponse;
import jp.co.scft.shienbe.reviewtext.mapper.ReviewTextMapper;
import jp.co.scft.shienbe.reviewtext.model.ReviewText;

import java.util.List;

@ApplicationScoped
public class ReviewTextRepository implements ReviewTextRepositoryInterface {

    @Inject
    ReviewTextMapper reviewTextMapper;

    @Override
    public Long create(ReviewText reviewText) {
        reviewTextMapper.insert(reviewText);
        return reviewText.getReviewId();
    }

    @Override
    public ReviewText findById(Long reviewId) {
        return reviewTextMapper.findById(reviewId);
    }

    @Override
    public Long countByUserId(Long userId) {
        return reviewTextMapper.countByUserId(userId);
    }

    @Override
    public ReviewText findByMessageIdAndUserId(Long messageId, Long userId) {
        return reviewTextMapper.findByMessageIdAndUserId(messageId, userId);
    }

    @Override
    public List<ReviewTextListDto> findByUserIdWithPagination(Long userId, int limit, int offset) {
        return reviewTextMapper.findByUserIdWithPagination(userId, limit, offset);
    }

    @Override
    public List<ReviewTextListDto> findByUserIdAndStatusWithPagination(Long userId, String status, int limit, int offset, String sortOrder) {
        return reviewTextMapper.findByUserIdAndStatusWithPagination(userId, status, limit, offset, sortOrder);
    }

    @Override
    public int updateStatus(Long reviewId, String status) {
        return reviewTextMapper.updateStatus(reviewId, status);
    }

    @Override
    public ViewOriginalDto findOriginalMessageByReviewId(Long reviewId) {
        return reviewTextMapper.findOriginalMessageByReviewId(reviewId);
    }

    @Override
    public ReviewStatsDto getStatsByUserId(Long userId) {
        return reviewTextMapper.getStatsByUserId(userId);
    }

    @Override
    public Long findPreviousReviewId(Long userId, Long currentReviewId) {
        return reviewTextMapper.findPreviousReviewId(userId, currentReviewId);
    }

    @Override
    public Long findNextReviewId(Long userId, Long currentReviewId) {
        return reviewTextMapper.findNextReviewId(userId, currentReviewId);
    }

    @Override
    public List<Long> filterReviewIds(Long userId, String displaySequence, String group) {
        // Handle "all" group
        if (group.equals("all")) {
            return switch (displaySequence) {
                case "old_to_new" -> reviewTextMapper.findAllReviewIdsOldToNew(userId);
                case "new_to_old" -> reviewTextMapper.findAllReviewIdsNewToOld(userId);
                case "random" -> reviewTextMapper.findAllReviewIdsRandom(userId);
                default -> throw new IllegalArgumentException("Invalid display sequence: " + displaySequence);
            };
        }
        
        // Handle "memorized" or "unmemorized" group
        return switch (displaySequence) {
            case "old_to_new" -> reviewTextMapper.findReviewIdsByStatusOldToNew(userId, group);
            case "new_to_old" -> reviewTextMapper.findReviewIdsByStatusNewToOld(userId, group);
            case "random" -> reviewTextMapper.findReviewIdsByStatusRandom(userId, group);
            default -> throw new IllegalArgumentException("Invalid display sequence: " + displaySequence);
        };
    }

    @Override
    public List<ReviewTextListDto> findByReviewIds(List<Long> reviewIds) {
        if (reviewIds == null || reviewIds.isEmpty()) {
            return List.of();
        }
        return reviewTextMapper.findByReviewIds(reviewIds);
    }
}
