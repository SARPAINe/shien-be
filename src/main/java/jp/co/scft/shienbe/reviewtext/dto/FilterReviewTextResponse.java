package jp.co.scft.shienbe.reviewtext.dto;

import java.util.List;

public record FilterReviewTextResponse(
        List<ReviewTextListResponse> data
) {
}
