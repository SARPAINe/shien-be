package jp.co.scft.shienbe.room.repository;

import jp.co.scft.shienbe.room.model.RoomMember;

import java.util.List;

public interface RoomMemberRepositoryInterface {
    int addRoomMembers(List<RoomMember> roomMembers);

    List<Long> findActiveMemberIdsByRoomId(Long roomId);

    int leaveRoom(Long roomId, Long userId);
}
