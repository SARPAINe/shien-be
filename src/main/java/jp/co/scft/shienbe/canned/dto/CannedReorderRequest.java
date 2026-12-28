package jp.co.scft.shienbe.canned.dto;

import java.util.List;

public record CannedReorderRequest(
        List<Long> cannedIds
) {
}
