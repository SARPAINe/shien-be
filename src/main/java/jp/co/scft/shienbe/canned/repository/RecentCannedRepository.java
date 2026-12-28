package jp.co.scft.shienbe.canned.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jp.co.scft.shienbe.canned.mapper.RecentCannedMapper;
import jp.co.scft.shienbe.canned.model.RecentCannedMessage;

import java.util.List;

@ApplicationScoped
public class RecentCannedRepository implements RecentCannedRepositoryInterface {

    @Inject
    RecentCannedMapper recentCannedMapper;

    @Override
    public void create(RecentCannedMessage message) {
        recentCannedMapper.insert(message);
    }

    @Override
    public List<RecentCannedMessage> findAllByUserId(Long userId) {
        return recentCannedMapper.findAllByUserId(userId);
    }

    @Override
    public int countByUserId(Long userId) {
        return recentCannedMapper.countByUserId(userId);
    }

    @Override
    public RecentCannedMessage findOldestByUserId(Long userId) {
        return recentCannedMapper.findOldestByUserId(userId);
    }

    @Override
    public RecentCannedMessage findByUserIdAndSystemCannedId(Long userId, Long systemCannedId) {
        return recentCannedMapper.findByUserIdAndSystemCannedId(userId, systemCannedId);
    }

    @Override
    public RecentCannedMessage findByUserIdAndMyTempCannedId(Long userId, Long myTempCannedId) {
        return recentCannedMapper.findByUserIdAndMyTempCannedId(userId, myTempCannedId);
    }

    @Override
    public void updateUsedAt(Long id) {
        recentCannedMapper.updateUsedAt(id);
    }

    @Override
    public int deleteById(Long id) {
        return recentCannedMapper.deleteById(id);
    }
}
