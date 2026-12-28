package jp.co.scft.shienbe.room.service;

import jp.co.scft.shienbe.room.dto.RoomEventDto;

import java.util.List;

public interface RoomEventServiceInterface {

    /**
     * Create a room event when users are added to a room
     * @param roomId Room ID
     * @param adderUserId User who added the members
     * @param addedUserIds List of user IDs that were added
     * @return Created room event DTO
     */
    RoomEventDto createUserAddedEvent(Long roomId, Long adderUserId, List<Long> addedUserIds);

    /**
     * Create a room event when a user leaves a room
     * @param roomId Room ID
     * @param userId User who left the room
     * @return Created room event DTO
     */
    RoomEventDto createUserLeftEvent(Long roomId, Long userId);

    /**
     * Create a room event when room information is updated
     * @param roomId Room ID
     * @param userId User who updated the room
     * @param newRoomName New room name
     * @return Created room event DTO
     */
    RoomEventDto createRoomUpdateEvent(Long roomId, Long userId, String newRoomName);

    /**
     * Find room events by room ID and message ID range
     * @param roomId Room ID
     * @param minMessageId Minimum message ID
     * @param maxMessageId Maximum message ID
     * @param userId User ID (for validation)
     * @return List of room event DTOs
     */
    List<RoomEventDto> findEventsByMessageRange(Long roomId, Long minMessageId, Long maxMessageId, Long userId);
}

