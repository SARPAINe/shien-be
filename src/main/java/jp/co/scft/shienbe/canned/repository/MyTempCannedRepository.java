package jp.co.scft.shienbe.canned.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jp.co.scft.shienbe.canned.mapper.MyTempCannedMapper;
import jp.co.scft.shienbe.canned.model.MyTempCannedMessage;

import java.util.List;

@ApplicationScoped
public class MyTempCannedRepository implements MyTempCannedRepositoryInterface {

    @Inject
    MyTempCannedMapper myTempCannedMapper;

    @Override
    public Long create(MyTempCannedMessage message) {
        myTempCannedMapper.insert(message);
        return message.getCannedId();
    }

    @Override
    public MyTempCannedMessage findById(Long cannedId) {
        return myTempCannedMapper.findById(cannedId);
    }

    @Override
    public List<MyTempCannedMessage> findAllByUserId(Long userId) {
        return myTempCannedMapper.findAllByUserId(userId);
    }

    @Override
    public Integer findMaxPositionByUserIdAndGroupType(Long userId, String groupType) {
        return myTempCannedMapper.findMaxPositionByUserIdAndGroupType(userId, groupType);
    }

    @Override
    public boolean isDuplicateMessageInGroup(Long userId, String japaneseText, String nativeText) {
        return myTempCannedMapper.isDuplicateMessageInGroup(userId, japaneseText, nativeText);
    }

    @Override
    public int countMessagesByUser(Long userId) {
        return myTempCannedMapper.countMessagesByUser(userId);
    }

    @Override
    public int deleteById(Long cannedId) {
        return myTempCannedMapper.deleteById(cannedId);
    }

    @Override
    public void decrementPositionsAfter(Long userId, String groupType, Integer deletedPosition) {
        myTempCannedMapper.decrementPositionsAfter(userId, groupType, deletedPosition);
    }

    @Override
    public void updatePosition(Long cannedId, Integer position, Long userId) {
        myTempCannedMapper.updatePosition(cannedId, position, userId);
    }
}
