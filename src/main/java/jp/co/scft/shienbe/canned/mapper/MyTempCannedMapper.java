package jp.co.scft.shienbe.canned.mapper;

import jp.co.scft.shienbe.canned.model.MyTempCannedMessage;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface MyTempCannedMapper {
    
    @Insert("""
        INSERT INTO my_temp_canned_message
            (user_id, japanese_text, native_text, group_type, position)
            VALUES (#{userId}, #{japaneseText}, #{nativeText}, #{groupType}, #{position})
    """)
    @Options(useGeneratedKeys = true, keyProperty = "cannedId", keyColumn = "canned_id")
    void insert(MyTempCannedMessage message);

    @Select("""
        SELECT canned_id, user_id, japanese_text, native_text, group_type, created_at, position
        FROM my_temp_canned_message
        WHERE canned_id = #{cannedId}
    """)
    MyTempCannedMessage findById(Long cannedId);

    @Select("""
        SELECT canned_id, user_id, japanese_text, native_text, group_type, created_at, position
        FROM my_temp_canned_message
        WHERE user_id = #{userId}
        ORDER BY group_type, position
    """)
    List<MyTempCannedMessage> findAllByUserId(Long userId);

    @Select("""
        SELECT COALESCE(MAX(position), -1)
        FROM my_temp_canned_message
        WHERE user_id = #{userId} AND group_type = #{groupType}
    """)
    Integer findMaxPositionByUserIdAndGroupType(@Param("userId") Long userId, @Param("groupType") String groupType);

    @Select("""
        SELECT COUNT(*) > 0
        FROM my_temp_canned_message
        WHERE user_id = #{userId}
        AND (japanese_text = #{japaneseText} OR native_text = #{nativeText})
    """)
    boolean isDuplicateMessageInGroup(@Param("userId") Long userId, 
                                      @Param("japaneseText") String japaneseText, @Param("nativeText") String nativeText);

    @Select("""
        SELECT COUNT(*)
        FROM my_temp_canned_message
        WHERE user_id = #{userId}
    """)
    int countMessagesByUser(@Param("userId") Long userId);

    @Delete("""
        DELETE FROM my_temp_canned_message
        WHERE canned_id = #{cannedId}
    """)
    int deleteById(@Param("cannedId") Long cannedId);

    @Update("""
        UPDATE my_temp_canned_message
        SET position = position - 1
        WHERE user_id = #{userId}
        AND group_type = #{groupType}
        AND position > #{deletedPosition}
    """)
    void decrementPositionsAfter(@Param("userId") Long userId, @Param("groupType") String groupType, 
                                  @Param("deletedPosition") Integer deletedPosition);

    @Update("""
        UPDATE my_temp_canned_message
        SET position = #{position}
        WHERE canned_id = #{cannedId} AND user_id = #{userId}
    """)
    void updatePosition(@Param("cannedId") Long cannedId, @Param("position") Integer position, @Param("userId") Long userId);
}
