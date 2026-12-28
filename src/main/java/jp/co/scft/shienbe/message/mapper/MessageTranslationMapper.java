package jp.co.scft.shienbe.message.mapper;

import jp.co.scft.shienbe.message.model.MessageTranslation;
import org.apache.ibatis.annotations.*;

@Mapper
public interface MessageTranslationMapper {

    @Insert("""
        INSERT INTO message_translations (message_id, japanese_text, vietnamese_text, indonesian_text, tagalog_text)
        VALUES (#{messageId}, #{japaneseText}, #{vietnameseText}, #{indonesianText}, #{tagalogText})
    """)
    @Options(useGeneratedKeys = true, keyProperty = "translationId", keyColumn = "translation_id")
    void insert(MessageTranslation messageTranslation);

    @Select("""
        SELECT
            translation_id as translationId,
            message_id as messageId,
            japanese_text as japaneseText,
            vietnamese_text as vietnameseText,
            indonesian_text as indonesianText,
            tagalog_text as tagalogText,
            created_at as createdAt
        FROM message_translations
        WHERE message_id = #{messageId}
    """)
    MessageTranslation findByMessageId(Long messageId);

    @Delete("""
        DELETE FROM message_translations
        WHERE message_id = #{messageId}
    """)
    int deleteByMessageId(Long messageId);

    @Insert("""
        INSERT INTO message_translations (message_id, japanese_text, vietnamese_text, indonesian_text, tagalog_text)
        VALUES (#{messageId}, #{japaneseText}, #{vietnameseText}, #{indonesianText}, #{tagalogText})
        ON DUPLICATE KEY UPDATE
            japanese_text = COALESCE(VALUES(japanese_text), japanese_text),
            vietnamese_text = COALESCE(VALUES(vietnamese_text), vietnamese_text),
            indonesian_text = COALESCE(VALUES(indonesian_text), indonesian_text),
            tagalog_text = COALESCE(VALUES(tagalog_text), tagalog_text)
    """)
    @Options(useGeneratedKeys = true, keyProperty = "translationId", keyColumn = "translation_id")
    void upsert(MessageTranslation messageTranslation);
}

