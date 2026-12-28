package jp.co.scft.shienbe.canned.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record CannedDeleteResponse(
        @JsonProperty("canned_id")
        Long cannedId
) {
}
