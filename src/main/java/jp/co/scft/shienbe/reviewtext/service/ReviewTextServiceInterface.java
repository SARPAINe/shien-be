package jp.co.scft.shienbe.reviewtext.service;

import jp.co.scft.shienbe.reviewtext.dto.FilterReviewTextRequest;
import jp.co.scft.shienbe.reviewtext.dto.FilterReviewTextResponse;
import jp.co.scft.shienbe.reviewtext.dto.ReviewTextListResponse;
import jp.co.scft.shienbe.reviewtext.dto.ReviewTextRegisterRequest;
import jp.co.scft.shienbe.reviewtext.dto.ReviewTextRegisterResponse;
import jp.co.scft.shienbe.reviewtext.dto.ReviewStatsResponse;
import jp.co.scft.shienbe.reviewtext.dto.UpdateStatusRequest;
import jp.co.scft.shienbe.reviewtext.dto.UpdateStatusResponse;
import jp.co.scft.shienbe.reviewtext.dto.ViewOriginalRequest;
import jp.co.scft.shienbe.reviewtext.dto.ViewOriginalResponse;

import java.util.List;

public interface ReviewTextServiceInterface {
    ReviewTextRegisterResponse registerReviewText(ReviewTextRegisterRequest request, Long userId);
    List<ReviewTextListResponse> getReviewTextsList(Long userId, Integer limit, Integer offset, String status);
    UpdateStatusResponse updateStatus(UpdateStatusRequest request, Long userId);
    ViewOriginalResponse viewOriginalMessage(ViewOriginalRequest request, Long userId);
    ReviewStatsResponse getReviewStats(Long userId);
    FilterReviewTextResponse filterReviewTexts(FilterReviewTextRequest request, Long userId);
}
