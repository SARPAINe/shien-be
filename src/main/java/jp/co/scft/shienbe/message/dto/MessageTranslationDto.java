package jp.co.scft.shienbe.message.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * DTO for message translation response
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record MessageTranslationDto(
    Long translationId,
    Long messageId,
    String japaneseText,
    String vietnameseText,
    String indonesianText,
    String tagalogText
) {
}

