package jp.co.scft.shienbe.room.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jp.co.scft.shienbe.room.mapper.RoomEventMapper;
import jp.co.scft.shienbe.room.model.RoomEvent;

import java.util.List;

@ApplicationScoped
public class RoomEventRepository implements RoomEventRepositoryInterface {

    @Inject
    RoomEventMapper roomEventMapper;

    @Override
    public Long create(RoomEvent roomEvent) {
        roomEventMapper.insert(roomEvent);
        Long eventId = roomEvent.getEventId();

        // Fetch the complete event with created_at timestamp
        RoomEvent savedEvent = roomEventMapper.findById(eventId);
        if (savedEvent != null) {
            roomEvent.setCreatedAt(savedEvent.getCreatedAt());
        }

        return eventId;
    }

    @Override
    public List<RoomEvent> findByRoomIdAndMessageRange(Long roomId, Long minMessageId, Long maxMessageId) {
        return roomEventMapper.findByRoomIdAndMessageRange(roomId, minMessageId, maxMessageId);
    }

    @Override
    public Long findLatestMessageIdByRoomId(Long roomId) {
        return roomEventMapper.findLatestMessageIdByRoomId(roomId);
    }
}

