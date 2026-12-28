package jp.co.scft.shienbe.canned.mapper;

import jp.co.scft.shienbe.canned.model.RecentCannedMessage;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface RecentCannedMapper {
    
    @Insert("""
        INSERT INTO recent_canned_message
            (user_id, system_canned_id, my_temp_canned_id, is_system)
            VALUES (#{userId}, #{systemCannedId}, #{myTempCannedId}, #{isSystem})
    """)
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    void insert(RecentCannedMessage message);

    @Select("""
        SELECT id, user_id, system_canned_id, my_temp_canned_id, used_at, is_system
        FROM recent_canned_message
        WHERE user_id = #{userId}
        ORDER BY used_at DESC
    """)
    List<RecentCannedMessage> findAllByUserId(Long userId);

    @Select("""
        SELECT COUNT(*)
        FROM recent_canned_message
        WHERE user_id = #{userId}
    """)
    int countByUserId(Long userId);

    @Select("""
        SELECT id, user_id, system_canned_id, my_temp_canned_id, used_at, is_system
        FROM recent_canned_message
        WHERE user_id = #{userId}
        ORDER BY used_at ASC
        LIMIT 1
    """)
    RecentCannedMessage findOldestByUserId(Long userId);

    @Select("""
        SELECT id, user_id, system_canned_id, my_temp_canned_id, used_at, is_system
        FROM recent_canned_message
        WHERE user_id = #{userId}
        AND system_canned_id = #{systemCannedId}
        AND is_system = 1
    """)
    RecentCannedMessage findByUserIdAndSystemCannedId(@Param("userId") Long userId, @Param("systemCannedId") Long systemCannedId);

    @Select("""
        SELECT id, user_id, system_canned_id, my_temp_canned_id, used_at, is_system
        FROM recent_canned_message
        WHERE user_id = #{userId}
        AND my_temp_canned_id = #{myTempCannedId}
        AND is_system = 0
    """)
    RecentCannedMessage findByUserIdAndMyTempCannedId(@Param("userId") Long userId, @Param("myTempCannedId") Long myTempCannedId);

    @Update("""
        UPDATE recent_canned_message
        SET used_at = (UTC_TIMESTAMP(6))
        WHERE id = #{id}
    """)
    void updateUsedAt(Long id);

    @Delete("""
        DELETE FROM recent_canned_message
        WHERE id = #{id}
    """)
    int deleteById(Long id);
}
