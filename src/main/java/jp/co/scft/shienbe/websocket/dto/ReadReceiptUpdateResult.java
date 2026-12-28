package jp.co.scft.shienbe.websocket.dto;

/**
 * Result DTO for read receipt update operations
 * Contains old and new read sequence numbers
 */
public record ReadReceiptUpdateResult(
    Long oldLastReadSeq,
    Long newLastReadSeq
) {
}

