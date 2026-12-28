package jp.co.scft.shienbe.room.repository;
import jp.co.scft.shienbe.room.model.RoomEvent;
import java.util.List;
public interface RoomEventRepositoryInterface {
    /**
     * Create a new room event
     * @param roomEvent Room event to create
     * @return Generated event ID
     */
    Long create(RoomEvent roomEvent);
    /**
     * Find room events by room ID and message ID range
     * @param roomId Room ID
     * @param minMessageId Minimum message ID (inclusive)
     * @param maxMessageId Maximum message ID (inclusive)
     * @return List of room events
     */
    List<RoomEvent> findByRoomIdAndMessageRange(Long roomId, Long minMessageId, Long maxMessageId);
    /**
     * Find the latest message ID in a room
     * @param roomId Room ID
     * @return Latest message ID or null if no messages exist
     */
    Long findLatestMessageIdByRoomId(Long roomId);
}
