package jp.co.scft.shienbe.user.dto;

import jp.co.scft.shienbe.user.User;
import jp.co.scft.shienbe.common.exception.ValidationException;
import io.quarkus.elytron.security.common.BcryptUtil;

import java.util.UUID;

/**
 * DTO for creating new users
 */
public record UserCreateDto(
        String firstName,
        String lastName,
        String email,
        String password,
        String avatarUrl,
        String imageKey,
        String nativeLanguage) {

    public UserCreateDto {
        if (firstName == null || firstName.trim().isEmpty()) {
            throw new ValidationException("First name cannot be empty");
        }
        if (lastName == null || lastName.trim().isEmpty()) {
            throw new ValidationException("Last name cannot be empty");
        }
        if (email == null || email.trim().isEmpty()) {
            throw new ValidationException("Email cannot be empty");
        }
        if (!isValidEmail(email)) {
            throw new ValidationException("Invalid email format");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new ValidationException("Password cannot be empty");
        }
        if (password.length() < 6) {
            throw new ValidationException("Password must be at least 6 characters long");
        }
        if (nativeLanguage != null && !isValidLanguage(nativeLanguage)) {
            throw new ValidationException("Native language must be 'ja', 'vi', 'id' or 'tl'");
        }
    }

    /**
     * Simple email validation
     */
    private static boolean isValidEmail(String email) {
        return email != null && email.contains("@") && email.contains(".");
    }

    /**
     * Validate supported languages
     */
    private static boolean isValidLanguage(String language) {
        return "ja".equals(language) || "vi".equals(language) || "id".equals(language) || "tl".equals(language);
    }

    public User toEntity() {
        User user = new User();
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEmail(email);
        user.setPasswordHash(hashedPassword()); // Use hashed password
        user.setAvatarUrl(avatarUrl);
        user.setImageKey(imageKey);
        user.setNativeLanguage(nativeLanguage != null ? nativeLanguage : "ja");
        user.setSessionId(UUID.randomUUID().toString()); // Generate session_id
        user.setStatus("active");
        return user;
    }

    /**
     * Hash the password using BCrypt
     * @return the hashed password
     */
    public String hashedPassword() {
        return BcryptUtil.bcryptHash(password);
    }

    // For backward compatibility with existing name field
    public String name() {
        return firstName + " " + lastName;
    }
}