package jp.co.scft.shienbe.websocket.dto;

/**
 * DTO for incoming MESSAGE_SEEN event from frontend
 */
public record MessageSeenEvent(
    Long roomId,
    Long messageId,
    Long roomSeq
) {
}

