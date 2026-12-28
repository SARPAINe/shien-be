package jp.co.scft.shienbe.message.service;

import jp.co.scft.shienbe.message.dto.*;

import java.util.List;

public interface MessageServiceInterface {

    /**
     * Create a new message and update room statistics in a single transaction
     * @param request Message creation request
     * @param senderUserId ID of the user sending the message
     * @return Created message DTO with user information
     */
    MessageDto createMessage(MessageCreateRequest request, Long senderUserId);

    /**
     * Get messages for a room with pagination
     * @param roomId Room ID
     * @param limit Number of messages to retrieve
     * @param offset Offset for pagination
     * @return List of message DTOs with user information
     */
    List<MessageDto> getMessagesByRoomId(Long roomId, int limit, int offset, Long userId);

    /**
     * Delete a message
     * @param messageId Message ID to delete
     * @param userId User ID requesting the deletion (must be the sender)
     * @return MessageDeleteResponse with deleted text and message ID
     */
    MessageDeleteResponse deleteMessage(Long messageId, Long userId);

    /**
     * Create or update message translation
     * @param messageId Message ID
     * @param request Translation request with language texts
     * @return Created/updated translation
     */
    MessageTranslationDto createOrUpdateTranslation(Long messageId, MessageTranslationRequest request);

    /**
     * Get message translation
     * @param messageId Message ID
     * @return Translation if exists, null otherwise
     */
    MessageTranslationDto getTranslation(Long messageId);

    /**
     * Mark messages as read in a room
     * @param messageMarkReadRequest Request containing room ID and last read message sequence
     * @param userId User ID marking messages as read
     * @return Response with updated read status
     */
    MessageMarkReadResponse markMessageAsRead(MessageMarkReadRequest messageMarkReadRequest, Long userId);


    List<RoomMemberReadStatusResponse> getRoomMembersWithReadStatus(Long roomId, Long messageRoomSeq, Long userId);
}

