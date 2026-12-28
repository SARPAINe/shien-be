package jp.co.scft.shienbe.user.service;

import jp.co.scft.shienbe.common.exception.ValidationException;
import jp.co.scft.shienbe.common.validation.UserValidator;
import jp.co.scft.shienbe.romanization.service.RomanizationService;
import jp.co.scft.shienbe.user.User;
import jp.co.scft.shienbe.user.dto.UserCreateDto;
import jp.co.scft.shienbe.user.dto.UserUpdateDto;
import jp.co.scft.shienbe.user.dto.UserDto;
import jp.co.scft.shienbe.user.repository.UserRepositoryInterface;
import jp.co.scft.shienbe.common.exception.ResourceNotFoundException;
import jp.co.scft.shienbe.common.exception.ResourceAlreadyExistsException;
import jp.co.scft.shienbe.auth.service.AuthService;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of UserService containing business logic for user operations.
 * Handles validation, business rules, and coordinates with repository layer.
 */
@ApplicationScoped
@Transactional
public class UserService implements UserServiceInterface {

    @Inject
    UserRepositoryInterface userRepository;

    @Inject
    UserValidator userValidator;

    @Inject
    RomanizationService romanizationService;

    @Inject
    AuthService authService;

    @Inject
    UserImageService userImageService;

    @Override
    public List<UserDto> getAllUsers() {
        List<User> users = userRepository.findAll();
        
        // Refresh presigned URLs for users if needed
        users = users.stream()
                .map(user -> {
                    if (userImageService.needsPresignedUrlRefresh(user)) {
                        return userImageService.generatePresignedUrlForAvatar(user);
                    }
                    return user;
                })
                .collect(Collectors.toList());
        
        return users.stream()
                .map(UserDto::from)
                .collect(Collectors.toList());
    }

    @Override
    public UserDto getUserById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        
        // Refresh presigned URL if needed
        if (userImageService.needsPresignedUrlRefresh(user)) {
            user = userImageService.generatePresignedUrlForAvatar(user);
        }
        
        return UserDto.from(user);
    }

    @Override
    public UserDto createUser(UserCreateDto userCreateDto) {
        // Validate business rules
        validateUserCreateDto(userCreateDto);

        // Check if email already exists
        if (userRepository.existsByEmail(userCreateDto.email())) {
            throw new ResourceAlreadyExistsException("User with email " + userCreateDto.email() + " already exists");
        }

        // Create and save user
        User user = userCreateDto.toEntity();

        // Generate romanized name
        String fullName = user.getFullName();
        String romanizedName = romanizationService.romanize(fullName, userCreateDto.nativeLanguage());
        user.setRomanizedName(romanizedName);

        System.out.println("Romanized name for " + fullName + " is: " + romanizedName);

        // If imageKey is provided, generate presigned URL for avatar
        if (userCreateDto.imageKey() != null && !userCreateDto.imageKey().trim().isEmpty()) {
            System.out.println("Generating presigned URL for imageKey: " + userCreateDto.imageKey());
            userImageService.generatePresignedUrlForAvatar(user);
        }

        System.out.println("Creating user: " + user);
        User savedUser = userRepository.save(user);

        return UserDto.from(savedUser);
    }

    @Override
    public UserDto updateUser(Long userId, UserUpdateDto userUpdateDto) {
        // Validate business rules
        userValidator.validateUsersExist(List.of(userId));

        validateUserUpdateDto(userUpdateDto);
        System.out.println("Updating user ID " + userId + " with data: " + userUpdateDto);

        // Check if user exists
        User existingUser = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        // Check if email is taken by another user (if email is being updated)
        if (userUpdateDto.email() != null &&
                userRepository.existsByEmailExcludingId(userUpdateDto.email(), userId)) {
            throw new ResourceAlreadyExistsException("Email " + userUpdateDto.email() + " is already taken");
        }

        boolean nameOrLanguageChanged = false;

        // Update only provided fields
        if (userUpdateDto.firstName() != null) {
            existingUser.setFirstName(userUpdateDto.firstName());
            nameOrLanguageChanged = true;
        }
        if (userUpdateDto.lastName() != null) {
            existingUser.setLastName(userUpdateDto.lastName());
            nameOrLanguageChanged = true;
        }
        if (userUpdateDto.email() != null) {
            existingUser.setEmail(userUpdateDto.email());
        }
        if (userUpdateDto.nativeLanguage() != null) {
            existingUser.setNativeLanguage(userUpdateDto.nativeLanguage());
            nameOrLanguageChanged = true;
        }
        if (userUpdateDto.avatarUrl() != null) {
            existingUser.setAvatarUrl(userUpdateDto.avatarUrl());
        }
        if (userUpdateDto.status() != null) {
            existingUser.setStatus(userUpdateDto.status());
        }

        if (nameOrLanguageChanged) {
            String fullName = existingUser.getFullName();
            String romanizedName = romanizationService.romanize(fullName, existingUser.getNativeLanguage());
            existingUser.setRomanizedName(romanizedName);
            System.out.println("Updated romanized name for " + fullName + " is: " + romanizedName);
        }

        if (userUpdateDto.status() != null && userUpdateDto.status().equals("inactive")) {
            authService.logoutFromAllDevices(userId);
        }
        
        User updatedUser = userRepository.update(existingUser);
        return UserDto.from(updatedUser);
    }

    @Override
    public void deleteUser(Long userId) {
        // Check if user exists
        userValidator.validateUsersExist(List.of(userId));

        // Log out user from all devices
        authService.logoutFromAllDevices(userId);

        boolean deleted = userRepository.deleteById(userId);
        if (!deleted) {
            throw new ResourceNotFoundException("User not found with id: " + userId);
        }
    }

    @Override
    public UserDto updateUserStatus(Long userId, String status) {
        // Validate status
        if (status == null || status.trim().isEmpty()) {
            throw new ValidationException("Status cannot be empty");
        }
        if (!status.equals("active") && !status.equals("inactive")) {
            throw new ValidationException("Status must be either 'active' or 'inactive'");
        }

        // Check if user exists
        User existingUser = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        // If status is set to inactive, log out from all devices
        if ("inactive".equals(status)) {
            authService.logoutFromAllDevices(userId);
        }

        // Update status
        existingUser.setStatus(status);
        User updatedUser = userRepository.update(existingUser);

        return UserDto.from(updatedUser);
    }

    @Override
    public boolean userExists(Long userId) {
        return userRepository.findById(userId).isPresent();
    }

    @Override
    public boolean isEmailAvailable(String email) {
        return !userRepository.existsByEmail(email);
    }

    @Override
    public boolean isEmailAvailableForUpdate(String email, Long excludeUserId) {
        return !userRepository.existsByEmailExcludingId(email, excludeUserId);
    }

    /**
     * Validate user creation/update data
     */
    private void validateUserCreateDto(UserCreateDto userCreateDto) {
        if (userCreateDto == null) {
            throw new ValidationException("User data cannot be null");
        }
        if (userCreateDto.firstName() == null || userCreateDto.firstName().trim().isEmpty()) {
            throw new ValidationException("First name cannot be empty");
        }
        if (userCreateDto.lastName() == null || userCreateDto.lastName().trim().isEmpty()) {
            throw new ValidationException("Last name cannot be empty");
        }
        if (userCreateDto.email() == null || userCreateDto.email().trim().isEmpty()) {
            throw new ValidationException("User email cannot be empty");
        }
        if (!isValidEmail(userCreateDto.email())) {
            throw new ValidationException("Invalid email format");
        }
    }

    /**
     * Validate user update data
     */
    private void validateUserUpdateDto(UserUpdateDto userUpdateDto) {
        if (userUpdateDto == null) {
            throw new ValidationException("User update data cannot be null");
        }
        if (!userUpdateDto.hasAnyUpdate()) {
            throw new ValidationException("At least one field must be provided for update");
        }
        // Additional validations are handled in the record's compact constructor
    }

    /**
     * Simple email validation
     */
    private boolean isValidEmail(String email) {
        return email != null && email.contains("@") && email.contains(".");
    }
}