package jp.co.scft.shienbe.reviewtext.dto;

public record ReviewTextListRequest(
        Integer limit,
        Integer offset
) {
}
