package jp.co.scft.shienbe.message.dto;

import java.util.List;

public record MessageCreateRequest(
    Long roomId,
    String body,
    String metadata,
    String senderLanguage,
    List<String> imageKeys
) {
    public MessageCreateRequest {
        // Default to empty list if null
        if (imageKeys == null) {
            imageKeys = List.of();
        }
    }
}

