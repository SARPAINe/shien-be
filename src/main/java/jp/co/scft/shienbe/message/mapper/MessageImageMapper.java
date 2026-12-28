package jp.co.scft.shienbe.message.mapper;

import jp.co.scft.shienbe.message.model.Message;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface MessageImageMapper {

    @Insert("INSERT INTO message_images (message_id, image_key, original_name, order_no, presigned_url, presigned_url_expires_at) " +
            "VALUES (#{messageId}, #{imageKey}, #{originalName}, #{orderNo}, #{presignedUrl}, #{presignedUrlExpiresAt})")
    @Options(useGeneratedKeys = true, keyProperty = "imageId")
    void insert(Message.MessageImage messageImage);

    @Select("SELECT image_id, message_id, presigned_url, image_key, presigned_url_expires_at " +
            "FROM message_images WHERE message_id = #{messageId} ORDER BY order_no")
    List<Message.MessageImage> findByMessageId(Long messageId);

    @Update("UPDATE message_images SET presigned_url = #{presignedUrl}, presigned_url_expires_at = #{presignedUrlExpiresAt} " +
            "WHERE image_id = #{imageId}")
    void updatePresignedUrl(Message.MessageImage messageImage);

    @Select("SELECT image_id, message_id, image_key, original_name, order_no, presigned_url, presigned_url_expires_at " +
            "FROM message_images WHERE image_id = #{imageId}")
    Message.MessageImage findById(Long imageId);

    @Delete("DELETE FROM message_images WHERE message_id = #{messageId}")
    void deleteByMessageId(Long messageId);
}

