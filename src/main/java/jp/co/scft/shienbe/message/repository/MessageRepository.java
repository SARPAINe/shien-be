package jp.co.scft.shienbe.message.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jp.co.scft.shienbe.message.dto.MessageBodyDto;
import jp.co.scft.shienbe.message.dto.MessageDto;
import jp.co.scft.shienbe.message.mapper.MessageMapper;
import jp.co.scft.shienbe.message.model.MemberLastReadMessageSeq;
import jp.co.scft.shienbe.message.model.Message;
import jp.co.scft.shienbe.message.model.MessageInfo;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@ApplicationScoped
public class MessageRepository implements MessageRepositoryInterface {

    @Inject
    MessageMapper messageMapper;

    @Override
    public Long create(Message message) {
        messageMapper.insert(message);
        return message.getMessageId();
    }

    @Override
    public List<MessageInfo> findByRoomId(Long roomId, int limit, int offset) {
        return messageMapper.findByRoomIdRaw(roomId, limit, offset);
    }

    @Override
    public MessageDto findById(Long messageId) {
        Map<String, Object> rawResult = messageMapper.findByIdRaw(messageId);
        return rawResult != null ? mapToMessageDto(rawResult) : null;
    }

    @Override
    public int softDelete(Long messageId, String deletedText) {
        return messageMapper.softDelete(messageId, deletedText);
    }

    @Override
    public int softDeleteAllByRoomId(Long roomId, String deletedText) {
        return messageMapper.softDeleteAllByRoomId(roomId, deletedText);
    }

    @Override
    public List<MemberLastReadMessageSeq> findActiveRoomMembersWithLastReadMessageSeq(Long roomId) {
        return messageMapper.findActiveRoomMembersWithLastReadMessageSeq(roomId);
    }

    @Override
    public Message findMessageSenderByMessageSeqAndRoomId(Long messageSeq, Long roomId) {
        return messageMapper.findMessageSenderByMessageSeqAndRoomId(messageSeq, roomId);
    }

    @Override
    public jp.co.scft.shienbe.message.model.LastNonDeletedMessage findLastNonDeletedMessage(Long roomId) {
        return messageMapper.findLastNonDeletedMessage(roomId);
    }

    /**
     * Convert raw Map data to MessageDto with nested MessageBodyDto
     */
    private MessageDto mapToMessageDto(Map<String, Object> row) {
        // Create MessageBodyDto from translation fields
        MessageBodyDto body = new MessageBodyDto(
            (String) row.get("japaneseText"),
            (String) row.get("vietnameseText"),
            (String) row.get("indonesianText"),
            (String) row.get("tagalogText")
        );

        // Create MessageDto with all fields
        return new MessageDto(
            ((Number) row.get("messageId")).longValue(),
            ((Number) row.get("roomId")).longValue(),
            ((Number) row.get("roomSeq")).longValue(),
            ((Number) row.get("senderUserId")).longValue(),
            (String) row.get("firstName"),
            (String) row.get("lastName"),
            (String) row.get("avatarUrl"),
            ((Number) row.get("messageSeen")).intValue(),
            (String) row.get("senderLanguage"),
            body,
            (String) row.get("metadata"),
            ((Number) row.get("isDeleted")).intValue(),
            (String) row.get("deletedText"),
            (LocalDateTime) row.get("createdAt"),
            Collections.emptyList() // images
        );
    }
}

