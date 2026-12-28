package jp.co.scft.shienbe.websocket.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jp.co.scft.shienbe.message.repository.RoomReadOffsetRepositoryInterface;
import jp.co.scft.shienbe.message.model.RoomReadOffset;
import jp.co.scft.shienbe.websocket.dto.ReadReceiptUpdateResult;
import org.jboss.logging.Logger;

/**
 * Service for managing read receipts (room_read_offsets)
 */
@ApplicationScoped
public class ReadReceiptService {

    @Inject
    Logger logger;

    @Inject
    RoomReadOffsetRepositoryInterface roomReadOffsetRepository;

    /**
     * Update the last read sequence for a user in a room
     *
     * @param userId The user ID
     * @param roomId The room ID
     * @param newSeq The new read sequence number
     * @return ReadReceiptUpdateResult with old and new seq, or null if no update needed
     */
    @Transactional
    public ReadReceiptUpdateResult updateLastReadSeq(long userId, long roomId, long newSeq) {
        // Load existing offset
        RoomReadOffset existingOffset = roomReadOffsetRepository.findByRoomIdAndUserId(roomId, userId);

        Long oldSeq = existingOffset.getLastReadMessageRoomSeq();

        // Only update if newSeq is greater than oldSeq
        if (newSeq > oldSeq) {
            existingOffset.setLastReadMessageRoomSeq(newSeq);
            int updated = roomReadOffsetRepository.update(existingOffset);

            if (updated > 0) {
                logger.infof("Updated read offset for user %d in room %d: %d -> %d",
                    userId, roomId, oldSeq, newSeq);
                return new ReadReceiptUpdateResult(oldSeq, newSeq);
            } else {
                logger.errorf("Failed to update read offset for user %d in room %d", userId, roomId);
                return null;
            }
        }

        // newSeq <= oldSeq, no update needed
        logger.debugf("Read offset not updated for user %d in room %d: newSeq=%d <= oldSeq=%d",
            userId, roomId, newSeq, oldSeq);
        return null;
    }
}

