package jp.co.scft.shienbe.message.repository;

import jp.co.scft.shienbe.message.dto.MessageDto;
import jp.co.scft.shienbe.message.model.LastNonDeletedMessage;
import jp.co.scft.shienbe.message.model.MemberLastReadMessageSeq;
import jp.co.scft.shienbe.message.model.Message;
import jp.co.scft.shienbe.message.model.MessageInfo;

import java.util.List;

public interface MessageRepositoryInterface {

    /**
     * Insert a new message
     * @param message Message to insert
     * @return Generated message ID
     */
    Long create(Message message);

    /**
     * Find messages by room ID with pagination (includes user information)
     *
     * @param roomId Room ID
     * @param limit  Number of messages to retrieve
     * @param offset Offset for pagination
     * @return List of messages with user information
     */
    List<MessageInfo> findByRoomId(Long roomId, int limit, int offset);

    /**
     * Find a message by ID (includes user information)
     * @param messageId Message ID
     * @return Message with user information or null if not found
     */
    MessageDto findById(Long messageId);

    /**
     * Soft delete a message
     * @param messageId Message ID to delete
     * @param deletedText Text to show for deleted message
     * @return Number of rows affected
     */
    int softDelete(Long messageId, String deletedText);

    /**
     * Soft delete all messages in a room
     * @param roomId Room ID
     * @param deletedText Text to show for deleted messages
     * @return Number of rows affected
     */
    int softDeleteAllByRoomId(Long roomId, String deletedText);

    List<MemberLastReadMessageSeq> findActiveRoomMembersWithLastReadMessageSeq(Long roomId);

    Message findMessageSenderByMessageSeqAndRoomId(Long messageSeq, Long roomId);

    /**
     * Find the last non-deleted message in a room
     * @param roomId Room ID
     * @return Last non-deleted message or null if no non-deleted messages exist
     */
    LastNonDeletedMessage findLastNonDeletedMessage(Long roomId);
}