package jp.co.scft.shienbe.reviewtext.repository;

import jp.co.scft.shienbe.reviewtext.dto.ReviewStatsDto;
import jp.co.scft.shienbe.reviewtext.dto.ReviewTextListDto;
import jp.co.scft.shienbe.reviewtext.dto.ReviewTextListResponse;
import jp.co.scft.shienbe.reviewtext.dto.ViewOriginalDto;
import jp.co.scft.shienbe.reviewtext.dto.ViewOriginalResponse;
import jp.co.scft.shienbe.reviewtext.model.ReviewText;

import java.util.List;

public interface ReviewTextRepositoryInterface {
    Long create(ReviewText reviewText);
    ReviewText findById(Long reviewId);
    Long countByUserId(Long userId);
    ReviewText findByMessageIdAndUserId(Long messageId, Long userId);
    List<ReviewTextListDto> findByUserIdWithPagination(Long userId, int limit, int offset);
    List<ReviewTextListDto> findByUserIdAndStatusWithPagination(Long userId, String status, int limit, int offset, String sortOrder);
    int updateStatus(Long reviewId, String status);
    ViewOriginalDto findOriginalMessageByReviewId(Long reviewId);
    ReviewStatsDto getStatsByUserId(Long userId);
    Long findPreviousReviewId(Long userId, Long currentReviewId);
    Long findNextReviewId(Long userId, Long currentReviewId);
    List<Long> filterReviewIds(Long userId, String displaySequence, String group);
    List<ReviewTextListDto> findByReviewIds(List<Long> reviewIds);
}
