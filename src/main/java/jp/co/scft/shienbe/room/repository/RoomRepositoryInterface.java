package jp.co.scft.shienbe.room.repository;

import jp.co.scft.shienbe.room.model.Room;
import jp.co.scft.shienbe.room.model.RoomInfo;
import jp.co.scft.shienbe.room.model.RoomUserInfo;

import java.util.List;

public interface RoomRepositoryInterface {

    List<RoomInfo> findAllRoomInfoByUserId(int limit, int offset, Long userId, String nativeLang);

    Long create(Room room);

    Room findById(Long roomId);

    Room updateRoom(Room room);

    RoomUserInfo findRoomUserInfo(Long roomId, Long userId);
}
