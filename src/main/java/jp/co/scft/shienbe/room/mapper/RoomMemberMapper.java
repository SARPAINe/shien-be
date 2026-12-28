package jp.co.scft.shienbe.room.mapper;

import jp.co.scft.shienbe.room.model.RoomMember;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface RoomMemberMapper {

    @Select("""
        SELECT r.user_id
        FROM room_members r
        JOIN users u on r.user_id = u.user_id
        WHERE room_id = #{roomId} AND u.status = 'active'
    """)
    List<Long> findActiveMemberIdsByRoomId(Long roomId);

    @Delete("""
        DELETE FROM room_members
        WHERE user_id = #{userId} AND room_id = #{roomId}
    """)
    int delete(Long roomId, Long userId);

    // XML-based query
    int batchInsert(@Param("members") List<RoomMember> members);
}
