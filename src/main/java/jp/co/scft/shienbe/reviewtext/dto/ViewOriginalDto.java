package jp.co.scft.shienbe.reviewtext.dto;

public record ViewOriginalDto(
        Long roomId,
        Long roomSeq,
        Long messageId,
        Long lastRoomSeq
) {
}
