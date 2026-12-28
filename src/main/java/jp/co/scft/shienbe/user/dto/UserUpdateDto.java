package jp.co.scft.shienbe.user.dto;

import jp.co.scft.shienbe.common.exception.ValidationException;

/**
 * Record for user update operations
 */
public record UserUpdateDto(
        String firstName,
        String lastName,
        String email,
        String nativeLanguage,
        String avatarUrl,
        String status) {
    public UserUpdateDto {
        // Validation for non-null required fields
        if (firstName != null && firstName.trim().isEmpty()) {
            throw new ValidationException("First name cannot be empty");
        }
        if (lastName != null && lastName.trim().isEmpty()) {
            throw new ValidationException("Last name cannot be empty");
        }
        if (email != null && email.trim().isEmpty()) {
            throw new ValidationException("Email cannot be empty");
        }
        if (email != null && !isValidEmail(email)) {
            throw new ValidationException("Invalid email format");
        }
        if (nativeLanguage != null && !isValidLanguage(nativeLanguage)) {
            throw new ValidationException("Native language must be 'ja', 'vi', 'id' or 'tl'");
        }
        if (status != null && !isValidStatus(status)) {
            throw new ValidationException("Status must be 'active', 'inactive', or 'pending'");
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

    /**
     * Validate user status
     */
    private static boolean isValidStatus(String status) {
        return "active".equals(status) || "inactive".equals(status) || "pending".equals(status);
    }

    /**
     * Check if any field is provided for update
     */
    public boolean hasAnyUpdate() {
        return firstName != null || lastName != null || email != null ||
                nativeLanguage != null || avatarUrl != null || status != null;
    }

    /**
     * Builder pattern for partial updates
     */
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String firstName;
        private String lastName;
        private String email;
        private String nativeLanguage;
        private String avatarUrl;
        private String status;

        public Builder firstName(String firstName) {
            this.firstName = firstName;
            return this;
        }

        public Builder lastName(String lastName) {
            this.lastName = lastName;
            return this;
        }

        public Builder email(String email) {
            this.email = email;
            return this;
        }

        public Builder nativeLanguage(String nativeLanguage) {
            this.nativeLanguage = nativeLanguage;
            return this;
        }

        public Builder avatarUrl(String avatarUrl) {
            this.avatarUrl = avatarUrl;
            return this;
        }

        public Builder status(String status) {
            this.status = status;
            return this;
        }

        public UserUpdateDto build() {
            return new UserUpdateDto(firstName, lastName, email, nativeLanguage, avatarUrl, status);
        }
    }
}