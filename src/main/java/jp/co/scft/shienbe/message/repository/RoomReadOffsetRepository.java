package jp.co.scft.shienbe.message.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jp.co.scft.shienbe.message.mapper.RoomReadOffsetMapper;
import jp.co.scft.shienbe.message.model.RoomReadOffset;

import java.util.List;

@ApplicationScoped
public class RoomReadOffsetRepository implements RoomReadOffsetRepositoryInterface {

    @Inject
    RoomReadOffsetMapper roomReadOffsetMapper;

    @Override
    public int update(RoomReadOffset roomReadOffset) {
        return roomReadOffsetMapper.update(roomReadOffset);
    }

    @Override
    public int batchInsert(List<RoomReadOffset> roomReadOffsets) {
        return roomReadOffsetMapper.batchInsert(roomReadOffsets);
    }

    @Override
    public int delete(Long roomId, Long userId) {
        return roomReadOffsetMapper.delete(roomId, userId);
    }

    @Override
    public RoomReadOffset findByRoomIdAndUserId(Long roomId, Long userId) {
        return roomReadOffsetMapper.findByRoomIdAndUserId(roomId, userId);
    }
}
