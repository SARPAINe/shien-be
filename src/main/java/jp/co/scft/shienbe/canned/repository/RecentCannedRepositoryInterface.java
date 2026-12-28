package jp.co.scft.shienbe.canned.repository;

import jp.co.scft.shienbe.canned.model.RecentCannedMessage;

import java.util.List;

public interface RecentCannedRepositoryInterface {
    void create(RecentCannedMessage message);
    List<RecentCannedMessage> findAllByUserId(Long userId);
    int countByUserId(Long userId);
    RecentCannedMessage findOldestByUserId(Long userId);
    RecentCannedMessage findByUserIdAndSystemCannedId(Long userId, Long systemCannedId);
    RecentCannedMessage findByUserIdAndMyTempCannedId(Long userId, Long myTempCannedId);
    void updateUsedAt(Long id);
    int deleteById(Long id);
}
