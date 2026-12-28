package jp.co.scft.shienbe.user.service;

import jp.co.scft.shienbe.user.dto.UserCreateDto;
import jp.co.scft.shienbe.user.dto.UserUpdateDto;
import jp.co.scft.shienbe.user.dto.UserDto;
import java.util.List;

/**
 * Service interface for User business operations.
 * Contains business logic and validation rules.
 */
public interface UserServiceInterface {

    /**
     * Get all users
     * 
     * @return List of UserDto
     */
    List<UserDto> getAllUsers();

    /**
     * Get user by ID
     * 
     * @param userId the user ID
     * @return UserDto if found
     * @throws UserNotFoundException if user not found
     */
    UserDto getUserById(Long userId);

    /**
     * Create a new user
     * 
     * @param userCreateDto the user creation data
     * @return the created UserDto
     * @throws UserEmailAlreadyExistsException if email already exists
     */
    UserDto createUser(UserCreateDto userCreateDto);

    /**
     * Update an existing user with partial data
     * 
     * @param userId        the user ID to update
     * @param userUpdateDto the updated user data (partial)
     * @return the updated UserDto
     * @throws UserNotFoundException           if user not found
     * @throws UserEmailAlreadyExistsException if email is taken by another user
     */
    UserDto updateUser(Long userId, UserUpdateDto userUpdateDto);

    /**
     * Delete a user
     * 
     * @param userId the user ID to delete
     * @throws UserNotFoundException if user not found
     */
    void deleteUser(Long userId);

    /**
     * Check if user exists by ID
     * 
     * @param userId the user ID
     * @return true if user exists
     */
    boolean userExists(Long userId);

    /**
     * Check if email is available for a new user
     * 
     * @param email the email to check
     * @return true if email is available
     */
    boolean isEmailAvailable(String email);

    /**
     * Check if email is available for updating an existing user
     * 
     * @param email         the email to check
     * @param excludeUserId the user ID to exclude from the check
     * @return true if email is available
     */
    boolean isEmailAvailableForUpdate(String email, Long excludeUserId);

    /**
     * Update user status
     * 
     * @param userId the user ID to update
     * @param status the new status (active/inactive)
     * @return the updated UserDto
     * @throws UserNotFoundException if user not found
     */
    UserDto updateUserStatus(Long userId, String status);
}