package jp.co.scft.shienbe.user.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jp.co.scft.shienbe.common.exception.ResourceNotFoundException;
import jp.co.scft.shienbe.s3.config.S3Config;
import jp.co.scft.shienbe.s3.service.S3Service;
import jp.co.scft.shienbe.user.User;
import jp.co.scft.shienbe.user.repository.UserRepositoryInterface;
import org.jboss.logging.Logger;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@ApplicationScoped
public class UserImageServiceImpl implements UserImageService {

    @Inject
    Logger logger;

    @Inject
    UserRepositoryInterface userRepository;

    @Inject
    S3Service s3Service;

    @Inject
    S3Config s3Config;

    @Override
    @Transactional
    public User generatePresignedUrlForAvatar(User user) {
        if (user == null || user.getImageKey() == null || user.getImageKey().trim().isEmpty()) {
            return user;
        }

        try {
            // Generate presigned URL for download
            Integer expirationMinutes = s3Config.getPresignedUrlExpirationMinutes();
            String presignedUrl = s3Service.generatePresignedUrl(user.getImageKey());
            LocalDateTime expiresAt = LocalDateTime.ofInstant(Instant.now(), ZoneOffset.UTC).plusMinutes(expirationMinutes);

            // Update user entity
            user.setAvatarUrl(presignedUrl);
            user.setPresignedUrlExpiresAt(expiresAt);

            // Update in database
            userRepository.update(user);

            logger.infof("Generated presigned URL for user avatar: userId=%d, imageKey=%s", 
                user.getUserId(), user.getImageKey());

            return user;

        } catch (Exception e) {
            logger.errorf(e, "Failed to generate presigned URL for user avatar: userId=%d", user.getUserId());
            // Return user with existing data rather than throwing exception
            return user;
        }
    }

    @Override
    public boolean needsPresignedUrlRefresh(User user) {
        if (user == null || user.getImageKey() == null || user.getImageKey().trim().isEmpty()) {
            return false;
        }

        // If presigned URL expiry is null, it needs refresh
        if (user.getPresignedUrlExpiresAt() == null) {
            return true;
        }

        // Refresh before expiry (buffer time from config)
        Integer bufferMinutes = s3Config.getPresignedUrlRefreshBufferMinutes();
        LocalDateTime refreshThreshold = LocalDateTime.ofInstant(Instant.now(), ZoneOffset.UTC).plusMinutes(bufferMinutes);
        
        // If the URL expires within the next minute (or already expired), refresh it
        return user.getPresignedUrlExpiresAt().isBefore(refreshThreshold);
    }

    @Override
    @Transactional
    public User updateUserProfileImage(Long userId, String imageKey) {
        // Find user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        // Set the image key
        user.setImageKey(imageKey);

        // Generate presigned URL
        return generatePresignedUrlForAvatar(user);
    }
}
