package jp.co.scft.shienbe.message.mapper;

import jp.co.scft.shienbe.message.model.LastNonDeletedMessage;
import jp.co.scft.shienbe.message.model.MemberLastReadMessageSeq;
import jp.co.scft.shienbe.message.model.Message;
import jp.co.scft.shienbe.message.model.MessageInfo;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface MessageMapper {

    @Insert("""
        INSERT INTO messages (room_id, room_seq, sender_user_id, body, metadata)
        VALUES (#{roomId}, #{roomSeq}, #{senderUserId}, #{body}, #{metadata})
    """)
    @Options(useGeneratedKeys = true, keyProperty = "messageId", keyColumn = "message_id")
    void insert(Message message);

    @Select("""
        SELECT 
            m.message_id as messageId,
            m.room_id as roomId,
            m.room_seq as roomSeq,
            m.sender_user_id as senderUserId,
            u.first_name as firstName,
            u.last_name as lastName,
            u.avatar_url as avatarUrl,
            u.presigned_url_expires_at as presignedUrlExpiresAt,
            u.native_language as senderLanguage,
            (
                SELECT COUNT(*)
                FROM room_read_offsets rro
                JOIN users u2 ON rro.user_id = u2.user_id
                WHERE rro.room_id = m.room_id
                  AND rro.last_read_message_room_seq >= m.room_seq
                  AND u2.status = 'active'
                  AND rro.user_id != m.sender_user_id
            ) as messageSeen,
            mt.japanese_text as japaneseText,
            mt.vietnamese_text as vietnameseText,
            mt.indonesian_text as indonesianText,
            mt.tagalog_text as tagalogText,
            m.metadata,
            CAST(m.is_deleted AS SIGNED) as isDeleted,
            m.deleted_text as deletedText,
            m.created_at as createdAt
        FROM messages m
        LEFT JOIN users u ON m.sender_user_id = u.user_id
        LEFT JOIN message_translations mt ON m.message_id = mt.message_id
        WHERE m.room_id = #{roomId}
        ORDER BY m.room_seq DESC
        LIMIT #{limit} OFFSET #{offset}
    """)
    List<MessageInfo> findByRoomIdRaw(Long roomId, int limit, int offset);

    @Select("""
        SELECT 
            m.message_id as messageId,
            m.room_id as roomId,
            m.room_seq as roomSeq,
            m.sender_user_id as senderUserId,
            u.first_name as firstName,
            u.last_name as lastName,
            u.avatar_url as avatarUrl,
            u.presigned_url_expires_at as presignedUrlExpiresAt,
            u.native_language as senderLanguage,
            (
                SELECT COUNT(*)
                FROM room_read_offsets rro
                JOIN users u2 ON rro.user_id = u2.user_id
                WHERE rro.room_id = m.room_id
                  AND rro.last_read_message_room_seq >= m.room_seq
                  AND u2.status = 'active'
                  AND rro.user_id != m.sender_user_id
            ) as messageSeen,
            mt.japanese_text as japaneseText,
            mt.vietnamese_text as vietnameseText,
            mt.indonesian_text as indonesianText,
            mt.tagalog_text as tagalogText,
            m.metadata,
            CAST(m.is_deleted AS SIGNED) as isDeleted,
            m.deleted_text as deletedText,
            m.created_at as createdAt
        FROM messages m
        LEFT JOIN users u ON m.sender_user_id = u.user_id
        LEFT JOIN message_translations mt ON m.message_id = mt.message_id
        WHERE m.message_id = #{messageId}
    """)
    Map<String, Object> findByIdRaw(Long messageId);

    @Update("""
        UPDATE messages
        SET is_deleted = 1, deleted_text = #{deletedText}
        WHERE message_id = #{messageId}
    """)
    int softDelete(@Param("messageId") Long messageId, @Param("deletedText") String deletedText);

    @Update("""
        UPDATE messages
        SET is_deleted = 1, deleted_text = #{deletedText}
        WHERE room_id = #{roomId} AND is_deleted = 0
    """)
    int softDeleteAllByRoomId(@Param("roomId") Long roomId, @Param("deletedText") String deletedText);

    @Select("""
            SELECT
                r.user_id,
                u.first_name,
                u.last_name,
                u.avatar_url,
                u.image_key,
                u.presigned_url_expires_at,
                rro.last_read_message_room_seq
            FROM room_members r
            JOIN users u ON r.user_id = u.user_id
            LEFT JOIN room_read_offsets rro ON r.user_id = rro.user_id AND r.room_id = rro.room_id
            WHERE r.room_id = #{roomId} AND u.status = 'active'
            ORDER BY u.romanized_name ASC
        """)
    List<MemberLastReadMessageSeq> findActiveRoomMembersWithLastReadMessageSeq(Long roomId);

    @Select("""
        SELECT sender_user_id
        FROM messages
        WHERE room_seq = #{messageSeq} AND room_id = #{roomId}
    """)
    Message findMessageSenderByMessageSeqAndRoomId(Long messageSeq, Long roomId);

    /**
     * Find the last non-deleted message in a room.
     * This is used to recompute room metadata when the last message is deleted.
     *
     * @param roomId Room ID
     * @return Last non-deleted message (messageId, roomSeq, createdAt) or null if none exist
     */
    @Select("""
        SELECT 
            message_id as messageId,
            room_seq as roomSeq,
            created_at as createdAt
        FROM messages
        WHERE room_id = #{roomId} AND is_deleted = 0
        ORDER BY room_seq DESC
        LIMIT 1
    """)
    LastNonDeletedMessage findLastNonDeletedMessage(Long roomId);
}

