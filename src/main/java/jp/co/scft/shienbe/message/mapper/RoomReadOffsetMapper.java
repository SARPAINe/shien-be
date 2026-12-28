package jp.co.scft.shienbe.message.mapper;

import jp.co.scft.shienbe.message.model.RoomReadOffset;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface RoomReadOffsetMapper {

    @Select("""
        SELECT room_id, user_id, last_read_message_room_seq, last_read_at
        FROM room_read_offsets
        WHERE room_id = #{roomId} AND user_id = #{userId}
    """)
    RoomReadOffset findByRoomIdAndUserId(Long roomId, Long userId);

    @Select("""
        SELECT room_id, user_id, last_read_message_room_seq, last_read_at
        FROM room_read_offsets
        WHERE user_id = #{userId}
    """)
    List<RoomReadOffset> findByUserId(Long userId);

    @Insert("""
        INSERT INTO room_read_offsets (room_id, user_id, last_read_message_room_seq)
        VALUES (#{roomId}, #{userId}, #{lastReadMessageRoomSeq})
    """)
    int insert(RoomReadOffset roomReadOffset);

    @Update("""
        UPDATE room_read_offsets
        SET last_read_message_room_seq = #{lastReadMessageRoomSeq}, last_read_at = (UTC_TIMESTAMP(6))
        WHERE user_id = #{userId} AND room_id = #{roomId}
    """)
    int update(RoomReadOffset roomReadOffset);

    @Delete("""
        DELETE FROM room_read_offsets
        WHERE user_id = #{userId} AND room_id = #{roomId}
    """)
    int delete(Long roomId, Long userId);

    // XML-based query
    int batchInsert(List<RoomReadOffset> roomReadOffsets);
}
