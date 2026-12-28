package jp.co.scft.shienbe.common.validation;

import jakarta.enterprise.context.ApplicationScoped;
import jp.co.scft.shienbe.common.exception.ForbiddenAccessException;
import jp.co.scft.shienbe.common.exception.ValidationException;
import jp.co.scft.shienbe.message.dto.MessageMarkReadRequest;
import jp.co.scft.shienbe.message.model.Message;
import jp.co.scft.shienbe.message.repository.MessageRepositoryInterface;
import jp.co.scft.shienbe.room.model.Room;
import jp.co.scft.shienbe.room.repository.RoomRepositoryInterface;
import org.jboss.logging.Logger;

@ApplicationScoped
public class MessageValidator {
    private static final Logger logger = Logger.getLogger(MessageValidator.class);

    public void validateMarkReadRequest(MessageMarkReadRequest request, RoomRepositoryInterface roomRepository) {

        Room room = roomRepository.findById(request.roomId());
        Long lastRoomSeq = room.getLastRoomSeq();
        
        if (request.lastReadMessageRoomSeq() > lastRoomSeq) {
            logger.warn("lastReadMessageRoomSeq exceeds room's lastRoomSeq");
            throw new ValidationException("Message sequence exceeds room's last message sequence");
        }
    }

    public void validateMessageBelongsToCurrentUser(Long messageSeq, Long roomId, Long userId, MessageRepositoryInterface messageRepository) {

        Message message = messageRepository.findMessageSenderByMessageSeqAndRoomId(messageSeq, roomId);

        if(message == null) {
            logger.warn("Message " + messageSeq + " not found in room " + roomId);
            throw new ValidationException("Message does not exist in the specified room");
        }

        boolean isOwner = message.getSenderUserId().equals(userId);

        if (!isOwner) {
            logger.warn("User " + userId + " attempted to access message " + messageSeq + " they do not own");
            throw new ForbiddenAccessException("This message does not belong to the current user");
        }
    }
}
