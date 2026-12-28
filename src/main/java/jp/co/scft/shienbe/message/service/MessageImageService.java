package jp.co.scft.shienbe.message.service;

import jp.co.scft.shienbe.message.dto.MessageImageDto;
import jp.co.scft.shienbe.message.model.Message;

import java.util.List;

public interface MessageImageService {

    /**
     * Create message images with presigned URLs
     * @param messageId The message ID
     * @param imageKeys List of S3 image keys
     * @return List of created message images with presigned URLs
     */
    List<MessageImageDto> createMessageImages(Long messageId, List<String> imageKeys);

    /**
     * Get message images by message ID
     * @param messageId The message ID
     * @return List of message images
     */
    List<MessageImageDto> getMessageImages(Long messageId);

    /**
     * Refresh presigned URLs for message images
     * @param images List of message images
     * @return List of message images with refreshed presigned URLs
     */
    List<MessageImageDto> refreshPresignedUrls(List<Message.MessageImage> images);

    /**
     * Convert entity to DTO
     */
    MessageImageDto toDto(Message.MessageImage messageImage);
}

