package jp.co.scft.shienbe.reviewtext.dto;

public record ViewOriginalResponse(
        Long roomId,
        Long roomSeq,
        Long messageId,
        Long offset
) {
}
