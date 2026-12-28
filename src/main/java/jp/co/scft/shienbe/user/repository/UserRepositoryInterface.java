package jp.co.scft.shienbe.user.repository;

import jp.co.scft.shienbe.user.User;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for User data access operations.
 * Provides abstraction over the data access layer.
 */
public interface UserRepositoryInterface {

    /**
     * Find all users
     * 
     * @return List of all users
     */
    List<User> findAll();

    /**
     * Find user by ID
     * 
     * @param userId the user ID
     * @return Optional containing the user if found
     */
    Optional<User> findById(Long userId);

    /**
     * Find user by email
     * 
     * @param email the email address
     * @return Optional containing the user if found
     */
    Optional<User> findByEmail(String email);

    /**
     * Save a new user
     * 
     * @param user the user to save
     * @return the saved user with generated ID
     */
    User save(User user);

    /**
     * Update an existing user
     * 
     * @param user the user to update
     * @return the updated user
     */
    User update(User user);

    /**
     * Delete user by ID
     * 
     * @param userId the user ID
     * @return true if user was deleted, false if not found
     */
    boolean deleteById(Long userId);

    /**
     * Check if email exists for a different user
     * 
     * @param email         the email to check
     * @param excludeUserId the user ID to exclude from the check
     * @return true if email exists for another user
     */
    boolean existsByEmailExcludingId(String email, Long excludeUserId);

    /**
     * Check if email exists
     * 
     * @param email the email to check
     * @return true if email exists
     */
    boolean existsByEmail(String email);

    List<User> findNameByIds(List<Long> userIds);

    List<User> findUsersByIds(List<Long> userIds);

    List<User> findActiveUsersExcludingIds(List<Long> userIds);

    List<User> getCreateRoomCandidateUsers(Long userId);

    /**
     * Update user's session ID
     *
     * @param userId    the user ID
     * @param sessionId the new session ID
     * @return true if updated successfully
     */
    boolean updateSessionId(Long userId, String sessionId);

    /**
     * Get user's current session ID
     *
     * @param userId the user ID
     * @return the session ID, or null if not found
     */
    String getSessionId(Long userId);
}