package jp.co.scft.shienbe.room.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jp.co.scft.shienbe.room.mapper.RoomMapper;
import jp.co.scft.shienbe.room.mapper.RoomMemberMapper;
import jp.co.scft.shienbe.room.model.Room;
import jp.co.scft.shienbe.room.model.RoomInfo;
import jp.co.scft.shienbe.room.model.RoomUserInfo;

import java.util.List;

@ApplicationScoped
public class RoomRepository implements RoomRepositoryInterface {

    @Inject
    RoomMapper roomMapper;

    @Inject
    RoomMemberMapper roomMemberMapper;

    @Override
    public List<RoomInfo> findAllRoomInfoByUserId(int limit, int offset, Long userId, String nativeLang) {
        List<RoomInfo> rooms = roomMapper.findAllRoomInfoByUserId(limit, offset, userId, nativeLang);
        return rooms;
    }

    @Override
    public Long create(Room room) {
        System.out.println("Roon Member Count" + room.getMemberCount());
        roomMapper.insert(room);
        return room.getRoomId();
    }

    @Override
    public Room findById(Long roomId) {
        return roomMapper.findById(roomId);
    }

    @Override
    public Room updateRoom(Room room) {
        int updatedRows = roomMapper.update(room);
        if (updatedRows == 0) {
            throw new RuntimeException("Room not found for update: " + room.getRoomName());
        }

        return roomMapper.findById(room.getRoomId());
    }

    @Override
    public RoomUserInfo findRoomUserInfo(Long roomId, Long userId) {
        return roomMapper.findByIdAndUserId(roomId, userId);
    }
}
