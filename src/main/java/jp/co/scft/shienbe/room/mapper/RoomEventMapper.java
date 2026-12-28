package jp.co.scft.shienbe.room.mapper;

import jp.co.scft.shienbe.room.model.RoomEvent;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface RoomEventMapper {

    @Insert("""
        INSERT INTO room_events (room_id, after_message_id, event_text)
        VALUES (#{roomId}, #{afterMessageId}, #{eventText})
    """)
    @Options(useGeneratedKeys = true, keyProperty = "eventId", keyColumn = "event_id")
    void insert(RoomEvent roomEvent);

    @Select("""
        SELECT event_id as eventId,
               room_id as roomId,
               after_message_id as afterMessageId,
               event_text as eventText,
               created_at as createdAt
        FROM room_events
        WHERE event_id = #{eventId}
    """)
    RoomEvent findById(@Param("eventId") Long eventId);

    @Select("""
        SELECT event_id as eventId,
               room_id as roomId,
               after_message_id as afterMessageId,
               event_text as eventText,
               created_at as createdAt
        FROM room_events
        WHERE room_id = #{roomId}
          AND after_message_id BETWEEN #{minMessageId} AND #{maxMessageId}
        ORDER BY after_message_id DESC
    """)
    List<RoomEvent> findByRoomIdAndMessageRange(@Param("roomId") Long roomId,
                                                  @Param("minMessageId") Long minMessageId,
                                                  @Param("maxMessageId") Long maxMessageId);

    @Select("""
        SELECT MAX(message_id)
        FROM messages
        WHERE room_id = #{roomId}
    """)
    Long findLatestMessageIdByRoomId(@Param("roomId") Long roomId);
}

