package jp.co.scft.shienbe.canned.mapper;

import jp.co.scft.shienbe.canned.model.SystemCannedMessage;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface SystemCannedMapper {

    @Select("""
        SELECT canned_id, japanese_text, vietnamese_text, indonesian_text, tagalog_text, group_type
        FROM system_canned_message
        ORDER BY group_type, canned_id
    """)
    @Results({
        @Result(property = "cannedId", column = "canned_id"),
        @Result(property = "japaneseText", column = "japanese_text"),
        @Result(property = "vietnameseText", column = "vietnamese_text"),
        @Result(property = "indonesianText", column = "indonesian_text"),
        @Result(property = "tagalogText", column = "tagalog_text"),
        @Result(property = "groupType", column = "group_type")
    })
    List<SystemCannedMessage> findAll();

    @Select("""
        SELECT canned_id, japanese_text, vietnamese_text, indonesian_text, tagalog_text, group_type
        FROM system_canned_message
        WHERE canned_id = #{cannedId}
    """)
    @Results({
        @Result(property = "cannedId", column = "canned_id"),
        @Result(property = "japaneseText", column = "japanese_text"),
        @Result(property = "vietnameseText", column = "vietnamese_text"),
        @Result(property = "indonesianText", column = "indonesian_text"),
        @Result(property = "tagalogText", column = "tagalog_text"),
        @Result(property = "groupType", column = "group_type")
    })
    SystemCannedMessage findById(Long cannedId);
}
