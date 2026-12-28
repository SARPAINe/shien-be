package jp.co.scft.shienbe.message.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * DTO for creating or updating message translations
 * All language fields are optional - only provide the languages you want to update
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record MessageTranslationRequest(
    String japaneseText,
    String vietnameseText,
    String indonesianText,
    String tagalogText
) {
}

