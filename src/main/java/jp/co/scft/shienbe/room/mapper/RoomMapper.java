package jp.co.scft.shienbe.room.mapper;

import jp.co.scft.shienbe.room.model.Room;
import jp.co.scft.shienbe.room.model.RoomInfo;
import jp.co.scft.shienbe.room.model.RoomUserInfo;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface RoomMapper {

    @Select("""
        SELECT r.room_id, r.room_name, r.last_message_at, r.message_count, r.member_count
        FROM rooms r
        JOIN room_members m ON r.room_id = m.room_id
        WHERE m.user_id = #{userId}
        ORDER BY r.last_message_at
        LIMIT #{limit} OFFSET #{offset}
    """)
    List<Room> findAllByUserId(int limit, int offset, Long userId);


    @Select("""
     SELECT
         r.room_id,
         r.room_name,
         r.created_at AS room_created_at,
         first_msg.created_at AS first_message_at,
         r.last_message_at,
         r.message_count,
         COUNT(DISTINCT CASE WHEN u.status = 'active' THEN rm.user_id END) AS member_count,
         CASE
             WHEN #{nativeLang} = 'ja' THEN mt.japanese_text
             WHEN #{nativeLang} = 'vi' THEN mt.vietnamese_text
             WHEN #{nativeLang} = 'id' THEN mt.indonesian_text
             WHEN #{nativeLang} = 'tl' THEN mt.tagalog_text
         END AS last_message_native_text,
         rro.last_read_message_room_seq,
         rm_user.joined_at,
         COALESCE(COUNT(DISTINCT mi.image_id), 0) AS last_message_image_count,
         r.last_message_id,
         m.body AS last_message_original_text,
         sender.user_id AS last_message_sender_id,
         sender.first_name AS last_message_sender_first_name,
         sender.last_name AS last_message_sender_last_name,
         r.presigned_url,
         r.presigned_url_expires_at
     FROM rooms r
     INNER JOIN room_members rm_user
         ON r.room_id = rm_user.room_id
         AND rm_user.user_id = #{userId}
     LEFT JOIN room_members rm
         ON r.room_id = rm.room_id
     LEFT JOIN users u
         ON rm.user_id = u.user_id AND u.status = 'active'
     LEFT JOIN message_translations mt
         ON r.last_message_id = mt.message_id
    LEFT JOIN messages m
        ON r.last_message_id = m.message_id
     LEFT JOIN room_read_offsets rro
         ON rro.room_id = r.room_id AND rro.user_id = #{userId}
     LEFT JOIN messages first_msg
         ON r.room_id = first_msg.room_id AND first_msg.room_seq = 1
     LEFT JOIN message_images mi
         ON r.last_message_id = mi.message_id
     LEFT JOIN users sender
         ON m.sender_user_id = sender.user_id
     GROUP BY
         r.room_id,
         r.room_name,
         r.created_at,
         r.last_message_at,
         r.last_message_id,
         r.message_count,
         m.body,
         m.is_deleted,
         m.deleted_text,
         rro.last_read_message_room_seq,
         rm_user.joined_at,
         first_msg.created_at,
         sender.user_id,
         sender.first_name,
         sender.last_name,
         r.presigned_url,
         r.presigned_url_expires_at
     ORDER BY GREATEST(COALESCE(r.last_message_at, r.created_at), rm_user.joined_at) DESC
     LIMIT #{limit} OFFSET #{offset};
    """)
    List<RoomInfo> findAllRoomInfoByUserId(int limit, int offset, Long userId, String nativeLang);

    @Insert("""
        INSERT INTO rooms (room_name, member_count, metadata, image_key)
        VALUES (#{roomName}, #{memberCount}, #{metadata}, #{imageKey})
    """)
    @Options(useGeneratedKeys = true, keyProperty = "roomId", keyColumn = "room_id")
    void insert(Room room);

    @Select("""
        SELECT r.room_id, r.room_name,
               COUNT(DISTINCT u.user_id) AS member_count,
               r.created_at, r.last_message_id, r.last_message_at,
               r.last_room_seq, r.message_count, r.metadata,
               r.image_key, r.presigned_url, r.presigned_url_expires_at
        FROM rooms r
        LEFT JOIN room_members m ON r.room_id = m.room_id
        LEFT JOIN users u ON m.user_id = u.user_id AND u.status = 'active'
        WHERE r.room_id = #{roomId}
        GROUP BY r.room_id, r.room_name, r.created_at, r.last_message_id, r.last_message_at, r.last_room_seq, r.message_count, r.metadata, r.image_key, r.presigned_url, r.presigned_url_expires_at
    """)
    Room findById(Long roomId);

    @Select("""
        SELECT r.room_id, r.room_name,
               COUNT(DISTINCT u.user_id) AS member_count,
               r.last_room_seq,
               rro.last_read_message_room_seq
        FROM rooms r
        LEFT JOIN room_members m ON r.room_id = m.room_id
        LEFT JOIN users u ON m.user_id = u.user_id AND u.status = 'active'
        LEFT JOIN room_read_offsets rro ON rro.room_id = r.room_id AND rro.user_id = #{userId}
        WHERE r.room_id = #{roomId}
        GROUP BY r.room_id, r.room_name, r.last_room_seq, rro.last_read_message_room_seq
    """)
    RoomUserInfo findByIdAndUserId(Long roomId, Long userId);

    @Update("""
        UPDATE rooms
        SET room_name = #{roomName}, last_message_at = #{lastMessageAt}, last_message_id = #{lastMessageId},
            last_room_seq = #{lastRoomSeq}, message_count = #{messageCount}, member_count = #{memberCount}, metadata = #{metadata},
            image_key = #{imageKey}, presigned_url = #{presignedUrl}, presigned_url_expires_at = #{presignedUrlExpiresAt}
        WHERE room_id = #{roomId}
    """)
    int update(Room room);
}
