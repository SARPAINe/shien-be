package jp.co.scft.shienbe.room.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jp.co.scft.shienbe.room.mapper.RoomMemberMapper;
import jp.co.scft.shienbe.room.model.RoomMember;

import java.util.List;

@ApplicationScoped
public class RoomMemberRepository implements RoomMemberRepositoryInterface {

    @Inject
    RoomMemberMapper roomMemberMapper;

    @Override
    public int addRoomMembers(List<RoomMember> roomMembers) {

        return roomMemberMapper.batchInsert(roomMembers);
    }

    @Override
    public List<Long> findActiveMemberIdsByRoomId(Long roomId) {

        return roomMemberMapper.findActiveMemberIdsByRoomId(roomId);
    }

    @Override
    public int leaveRoom(Long roomId, Long userId) {

        return roomMemberMapper.delete(roomId, userId);
    }
}
