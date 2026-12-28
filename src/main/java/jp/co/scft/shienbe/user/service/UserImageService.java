package jp.co.scft.shienbe.user.service;

import jp.co.scft.shienbe.user.User;

public interface UserImageService {

    /**
     * Generate and save presigned URL for user's avatar
     * @param user The user entity
     * @return The user with updated presigned URL
     */
    User generatePresignedUrlForAvatar(User user);

    /**
     * Check if presigned URL needs refresh
     * @param user The user entity
     * @return true if URL needs refresh
     */
    boolean needsPresignedUrlRefresh(User user);

    /**
     * Upload user profile image and update avatar
     * @param userId The user ID
     * @param imageKey The S3 image key
     * @return The updated user
     */
    User updateUserProfileImage(Long userId, String imageKey);
}
