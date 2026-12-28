package jp.co.scft.shienbe.message.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jp.co.scft.shienbe.message.dto.MessageImageDto;
import jp.co.scft.shienbe.message.mapper.MessageImageMapper;
import jp.co.scft.shienbe.message.model.Message;
import jp.co.scft.shienbe.s3.config.S3Config;
import jp.co.scft.shienbe.s3.service.S3Service;
import org.jboss.logging.Logger;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class MessageImageServiceImpl implements MessageImageService {

    @Inject
    Logger logger;

    @Inject
    MessageImageMapper messageImageMapper;

    @Inject
    S3Service s3Service;

    @Inject
    S3Config s3Config;

    @Override
    @Transactional
    public List<MessageImageDto> createMessageImages(Long messageId, List<String> imageKeys) {
        if (imageKeys == null || imageKeys.isEmpty()) {
            return List.of();
        }

        List<MessageImageDto> result = new ArrayList<>();

        for (int i = 0; i < imageKeys.size(); i++) {
            String imageKey = imageKeys.get(i);

            try {
                // Generate presigned URL for download
                Integer expirationMinutes = s3Config.getPresignedUrlExpirationMinutes();
                String presignedUrl = s3Service.generatePresignedUrl(imageKey);
                LocalDateTime expiresAt = LocalDateTime.ofInstant(Instant.now(), ZoneOffset.UTC).plusMinutes(expirationMinutes);

                // Create message image entity
                Message.MessageImage messageImage = new Message.MessageImage();
                messageImage.setMessageId(messageId);
                messageImage.setImageKey(imageKey);
                messageImage.setOriginalName(extractOriginalName(imageKey));
                messageImage.setOrderNo(i + 1);
                messageImage.setPresignedUrl(presignedUrl);
                messageImage.setPresignedUrlExpiresAt(expiresAt);

                // Insert into database
                messageImageMapper.insert(messageImage);

                // Convert to DTO
                result.add(toDto(messageImage));

                logger.infof("Created message image: messageId=%d, imageKey=%s, imageId=%d",
                    messageId, imageKey, messageImage.getImageId());

            } catch (Exception e) {
                logger.errorf(e, "Failed to create message image for key: %s", imageKey);
                // Continue with other images even if one fails
            }
        }

        return result;
    }

    @Override
    public List<MessageImageDto> getMessageImages(Long messageId) {
        List<Message.MessageImage> images = messageImageMapper.findByMessageId(messageId);

        // Check if presigned URLs need refresh
        List<MessageImageDto> result = new ArrayList<>();
        boolean needsRefresh = false;

        for (Message.MessageImage image : images) {
            if (image.getPresignedUrlExpiresAt() == null ||
                image.getPresignedUrlExpiresAt().isBefore(LocalDateTime.ofInstant(Instant.now(), ZoneOffset.UTC))) {
                needsRefresh = true;
                break;
            }
        }

        // Refresh if needed
        if (needsRefresh) {
            return refreshPresignedUrls(images);
        }

        // Convert to DTOs
        for (Message.MessageImage image : images) {
            result.add(toDto(image));
        }

        return result;
    }

    @Override
    @Transactional
    public List<MessageImageDto> refreshPresignedUrls(List<Message.MessageImage> images) {
        List<MessageImageDto> result = new ArrayList<>();

        for (Message.MessageImage image : images) {
            try {
                // Generate new presigned URL
                Integer expirationMinutes = s3Config.getPresignedUrlExpirationMinutes();
                String presignedUrl = s3Service.generatePresignedUrl(image.getImageKey());
                LocalDateTime expiresAt = LocalDateTime.ofInstant(Instant.now(), ZoneOffset.UTC).plusMinutes(expirationMinutes);

                // Update entity
                image.setPresignedUrl(presignedUrl);
                image.setPresignedUrlExpiresAt(expiresAt);

                // Update in database
                messageImageMapper.updatePresignedUrl(image);

                result.add(toDto(image));

                logger.debugf("Refreshed presigned URL for image: imageId=%d", image.getImageId());

            } catch (Exception e) {
                logger.errorf(e, "Failed to refresh presigned URL for image: %d", image.getImageId());
                // Add with expired URL rather than skipping
                result.add(toDto(image));
            }
        }

        return result;
    }

    @Override
    public MessageImageDto toDto(Message.MessageImage messageImage) {
        return new MessageImageDto(
            messageImage.getImageId(),
            messageImage.getMessageId(),
            messageImage.getImageKey(),
            messageImage.getOriginalName(),
            messageImage.getOrderNo(),
            messageImage.getPresignedUrl(),
            messageImage.getPresignedUrlExpiresAt()
        );
    }

    /**
     * Extract original filename from S3 key
     * Example: images/1699876543210/uuid.jpg -> uuid.jpg
     */
    private String extractOriginalName(String imageKey) {
        if (imageKey == null) {
            return null;
        }
        int lastSlash = imageKey.lastIndexOf('/');
        if (lastSlash >= 0 && lastSlash < imageKey.length() - 1) {
            return imageKey.substring(lastSlash + 1);
        }
        return imageKey;
    }
}
