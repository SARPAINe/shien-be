package jp.co.scft.shienbe.message.repository;

import jp.co.scft.shienbe.message.model.RoomReadOffset;

import java.util.List;

public interface RoomReadOffsetRepositoryInterface {

    int update(RoomReadOffset roomReadOffset);

    int batchInsert(List<RoomReadOffset> roomReadOffsets);

    int delete(Long roomId, Long userId);

    RoomReadOffset findByRoomIdAndUserId(Long roomId, Long userId);
}
