package jp.co.scft.shienbe.message.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * DTO for message body with translations
 */
@JsonInclude(JsonInclude.Include.ALWAYS)
public record MessageBodyDto(
    String japaneseText,
    String vietnameseText,
    String indonesianText,
    String tagalogText
) {
}

