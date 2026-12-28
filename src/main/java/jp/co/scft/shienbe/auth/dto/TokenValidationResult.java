package jp.co.scft.shienbe.auth.dto;

/**
 * Immutable result of token validation operations
 */
public record TokenValidationResult(
        boolean isValid,
        String reason,
        Long userId,
        String tokenType
) {
    /**
     * Create a valid token result
     */
    public static TokenValidationResult valid(Long userId, String tokenType) {
        return new TokenValidationResult(true, null, userId, tokenType);
    }

    /**
     * Create an invalid token result
     */
    public static TokenValidationResult invalid(String reason) {
        return new TokenValidationResult(false, reason, null, null);
    }

    /**
     * Create an invalid token result for expired tokens
     */
    public static TokenValidationResult expired() {
        return invalid("Token has expired");
    }

    /**
     * Create an invalid token result for revoked tokens
     */
    public static TokenValidationResult revoked() {
        return invalid("Token has been revoked");
    }
}