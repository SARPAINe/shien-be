package jp.co.scft.shienbe.canned.service;

import jp.co.scft.shienbe.canned.dto.CannedCreateRequest;
import jp.co.scft.shienbe.canned.dto.CannedCreateResponse;
import jp.co.scft.shienbe.canned.dto.CannedDeleteResponse;
import jp.co.scft.shienbe.canned.dto.CannedMessageDto;
import jp.co.scft.shienbe.canned.dto.CannedReorderRequest;
import jp.co.scft.shienbe.canned.dto.CannedReorderResponse;
import jp.co.scft.shienbe.canned.dto.RecentCannedRequest;
import jp.co.scft.shienbe.canned.dto.RecentCannedResponse;

import java.util.List;

public interface CannedServiceInterface {
    CannedCreateResponse createCannedMessage(CannedCreateRequest cannedCreateRequest, Long userId);
    List<CannedMessageDto> getAllCannedMessages(Long userId);
    CannedDeleteResponse deleteCannedMessage(Long cannedId, Long userId);
    CannedReorderResponse reorderCannedMessages(CannedReorderRequest cannedReorderRequest, Long userId);
    void addRecentCannedMessage(RecentCannedRequest recentCannedRequest, Long userId);
    List<RecentCannedResponse> getRecentCannedMessages(Long userId);
}
