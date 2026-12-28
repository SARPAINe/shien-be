package jp.co.scft.shienbe.canned.repository;

import jp.co.scft.shienbe.canned.model.MyTempCannedMessage;

import java.util.List;

public interface MyTempCannedRepositoryInterface {
    Long create(MyTempCannedMessage message);
    MyTempCannedMessage findById(Long cannedId);
    List<MyTempCannedMessage> findAllByUserId(Long userId);
    Integer findMaxPositionByUserIdAndGroupType(Long userId, String groupType);
    boolean isDuplicateMessageInGroup(Long userId, String japaneseText, String nativeText);
    int countMessagesByUser(Long userId);
    int deleteById(Long cannedId);
    void decrementPositionsAfter(Long userId, String groupType, Integer deletedPosition);
    void updatePosition(Long cannedId, Integer position, Long userId);
}
